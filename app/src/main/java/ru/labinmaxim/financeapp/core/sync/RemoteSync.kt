package ru.labinmaxim.financeapp.core.sync

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.retryOn5xx
import ru.labinmaxim.financeapp.core.network.dto.AccountCreateRequestDto
import ru.labinmaxim.financeapp.core.network.dto.AccountDto
import ru.labinmaxim.financeapp.core.network.dto.AccountUpdateRequestDto
import ru.labinmaxim.financeapp.core.network.dto.CategoryDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionRequestDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto
import java.io.IOException
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Two-way bridge between the network and Room. [pullAll] refreshes the local
 * cache from the server; [drainPendingOperations] pushes queued offline mutations.
 * All network calls are guarded so an offline device never crashes the app —
 * callers decide whether to surface or ignore the failure.
 */
@Singleton
class RemoteSync @Inject constructor(
    private val api: FinanceApi,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val pendingDao: PendingOperationDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    /**
     * Pulls accounts, categories and transactions for the given date range into
     * Room. Throws on network failure so a caller can react (or swallow it).
     */
    suspend fun pullAll(startDate: String, endDate: String) = withContext(ioDispatcher) {
        val accounts = retryOn5xx { api.getAccounts() }
        // Drop synced accounts the server no longer reports (deleted elsewhere),
        // then refresh the rest — re-applying un-synced local balance deltas so the
        // optimistic balance survives the pull (see [pendingBalanceDeltasByAccount]).
        pruneSyncedAccounts(keepServerIds = accounts.map { it.id }.toSet())
        val pendingDeltas = pendingBalanceDeltasByAccount()
        accounts.forEach { upsertAccount(it, pendingDeltas[it.id] ?: BigDecimal.ZERO) }

        val categories = retryOn5xx { api.getCategories() }
        categoryDao.upsertAll(categories.map { it.toEntity() })

        // Collect the whole range first: if a per-account request fails we throw
        // before pruning, so a network hiccup never wipes the cached transactions.
        val transactions = accounts.flatMap { account ->
            retryOn5xx { api.getTransactionsForPeriod(account.id, startDate, endDate) }
        }
        pruneSyncedTransactions(startDate, endDate, keepServerIds = transactions.map { it.id }.toSet())
        transactions.forEach { upsertTransaction(it) }
    }

    /**
     * Removes locally-cached SYNCED accounts the server no longer returns. Rows with
     * un-pushed local changes (PENDING/DELETED) are left untouched — their queued op
     * owns them until it drains.
     */
    private suspend fun pruneSyncedAccounts(keepServerIds: Set<Int>) {
        accountDao.getSynced()
            .filter { it.serverId != null && it.serverId !in keepServerIds }
            .forEach { accountDao.deleteByLocalId(it.localId) }
    }

    /**
     * Removes locally-cached SYNCED transactions in [startDate]..[endDate] that the
     * server no longer returns for that range. PENDING/DELETED rows are left for
     * their queued op.
     */
    private suspend fun pruneSyncedTransactions(startDate: String, endDate: String, keepServerIds: Set<Int>) {
        transactionDao.getSyncedInRange(startDate, endDate)
            .filter { it.serverId != null && it.serverId !in keepServerIds }
            .forEach { transactionDao.deleteByLocalId(it.localId) }
    }

    /**
     * Drains the offline mutation queue in order. Returns `false` when a network
     * or retryable server error interrupts it (the worker should retry, keeping
     * the op); a genuinely unrecoverable server rejection (e.g. 400/422) drops the
     * poison op and continues. An op whose prerequisite is not ready yet (e.g. a
     * transaction whose account has not synced) is left in the queue for the next
     * pass without being treated as a failure.
     */
    suspend fun drainPendingOperations(): Boolean = withContext(ioDispatcher) {
        val ops = pendingDao.getAllOrdered()
        for (op in ops) {
            try {
                val handled = when (op.entityType) {
                    EntityType.TRANSACTION -> drainTransaction(op)
                    EntityType.ACCOUNT -> drainAccount(op)
                }
                if (handled) pendingDao.deleteByLocalId(op.localId)
                // handled == false: prerequisite not ready, keep the op for later.
            } catch (e: IOException) {
                return@withContext false
            } catch (e: HttpException) {
                if (isRetryable(e.code())) {
                    // Transient/auth failure (e.g. expired token): keep the op and
                    // let the worker retry instead of silently losing the mutation.
                    return@withContext false
                }
                // Unrecoverable client rejection (e.g. 400/422): drop the poison op AND
                // reconcile the orphaned row, otherwise the entity stays PENDING forever.
                pendingDao.deleteByLocalId(op.localId)
                reconcileRejected(op)
            }
        }
        true
    }

    /** Whether an HTTP status should be retried (op kept) rather than dropped. */
    private fun isRetryable(code: Int): Boolean =
        code == 401 || code == 408 || code == 429 || code in 500..599

    /**
     * After a mutation is permanently rejected by the server (poison op dropped), leaves the
     * local row in a consistent, non-stuck state instead of a forever-PENDING orphan:
     * - a rejected CREATE never reached the server → remove the local row;
     * - a rejected UPDATE/DELETE → mark the row SYNCED so it stops being PENDING; the next
     *   pull reconciles it with the server's truth.
     */
    private suspend fun reconcileRejected(op: PendingOperationEntity) {
        when (op.entityType) {
            EntityType.TRANSACTION -> when (op.opType) {
                OpType.CREATE -> transactionDao.deleteByLocalId(op.targetLocalId)
                OpType.UPDATE, OpType.DELETE ->
                    transactionDao.getByLocalId(op.targetLocalId)?.let {
                        transactionDao.update(it.copy(syncState = SyncState.SYNCED))
                    }
            }

            EntityType.ACCOUNT -> when (op.opType) {
                OpType.CREATE -> accountDao.deleteByLocalId(op.targetLocalId)
                OpType.UPDATE, OpType.DELETE ->
                    accountDao.getByLocalId(op.targetLocalId)?.let {
                        accountDao.update(it.copy(syncState = SyncState.SYNCED))
                    }
            }
        }
    }

    /** @return true if the op was fully handled and can be removed from the queue. */
    private suspend fun drainTransaction(op: PendingOperationEntity): Boolean {
        val entity = transactionDao.getByLocalId(op.targetLocalId) ?: return true
        return when (op.opType) {
            OpType.CREATE -> {
                val accountServerId = resolveAccountServerId(entity) ?: return false
                val dto = retryOn5xx { api.createTransaction(entity.toRequest(accountServerId)) }
                transactionDao.update(
                    entity.copy(serverId = dto.id, accountId = accountServerId, syncState = SyncState.SYNCED),
                )
                true
            }

            OpType.UPDATE -> {
                // The row's own CREATE has not been pushed yet: keep this op for later.
                if (entity.serverId == null) return false
                val accountServerId = resolveAccountServerId(entity) ?: return false
                retryOn5xx { api.updateTransaction(entity.serverId, entity.toRequest(accountServerId)) }
                transactionDao.update(entity.copy(accountId = accountServerId, syncState = SyncState.SYNCED))
                true
            }

            OpType.DELETE -> {
                entity.serverId?.let { id -> retryOn5xx { api.deleteTransaction(id) } }
                transactionDao.deleteByLocalId(entity.localId)
                true
            }
        }
    }

    /**
     * Resolves the owning account's server id, preferring the local link so a
     * transaction on an offline-created account picks up the server id assigned by
     * that account's own (earlier) CREATE op. Returns null when the account has not
     * synced yet, signalling the caller to defer this op.
     */
    private suspend fun resolveAccountServerId(tx: TransactionEntity): Int? {
        tx.accountLocalId?.let { localId ->
            accountDao.getByLocalId(localId)?.serverId?.let { return it }
        }
        return tx.accountId.takeIf { it != 0 }
    }

    /** @return true if the op was fully handled and can be removed from the queue. */
    private suspend fun drainAccount(op: PendingOperationEntity): Boolean {
        val entity = accountDao.getByLocalId(op.targetLocalId) ?: return true
        return when (op.opType) {
            OpType.CREATE -> {
                val dto = retryOn5xx {
                    api.createAccount(
                        AccountCreateRequestDto(
                            name = entity.name,
                            emoji = entity.emoji,
                            balance = serverBalanceFor(entity),
                            currency = entity.currency,
                        ),
                    )
                }
                accountDao.update(entity.copy(serverId = dto.id, syncState = SyncState.SYNCED))
                true
            }

            OpType.UPDATE -> {
                // Not yet created on the server: keep this op until the CREATE lands.
                if (entity.serverId == null) return false
                retryOn5xx {
                    api.updateAccount(
                        entity.serverId,
                        AccountUpdateRequestDto(
                            name = entity.name,
                            emoji = entity.emoji,
                            balance = serverBalanceFor(entity),
                            currency = entity.currency,
                        ),
                    )
                }
                accountDao.update(entity.copy(syncState = SyncState.SYNCED))
                true
            }

            OpType.DELETE -> {
                entity.serverId?.let { id -> retryOn5xx { api.deleteAccount(id) } }
                accountDao.deleteByLocalId(entity.localId)
                true
            }
        }
    }

    private suspend fun upsertAccount(dto: AccountDto, pendingDelta: BigDecimal = BigDecimal.ZERO) {
        val existing = accountDao.getByServerId(dto.id)
        // Never clobber a row with un-pushed local changes: the queued op is the
        // source of truth until it drains, otherwise an offline edit/delete is lost.
        if (existing != null && existing.syncState != SyncState.SYNCED) return
        // Server balance + still-un-synced local deltas, so an optimistic offline
        // add/delete isn't reverted by the pull before its transaction reaches the server.
        val balance = if (pendingDelta.signum() == 0) {
            dto.balance
        } else {
            ((dto.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO) + pendingDelta).toPlainString()
        }
        val entity = AccountEntity(
            localId = existing?.localId ?: 0,
            serverId = dto.id,
            name = dto.name,
            emoji = dto.emoji,
            balance = balance,
            currency = dto.currency,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt,
            syncState = SyncState.SYNCED,
        )
        if (existing == null) accountDao.insert(entity) else accountDao.update(entity)
    }

    /**
     * Net balance effect of still-un-synced transactions, keyed by account server id.
     * Only the cleanly-computable cases are included:
     * - a PENDING create (no serverId) → the server balance doesn't know it yet, so add it;
     * - a PENDING delete (DELETED, has serverId) → the server balance still counts it, so subtract it.
     * A PENDING update is skipped: reconstructing (new − old) would need the old amount, which the
     * row no longer holds; it self-heals once the update drains and the next pull reflects it.
     */
    private suspend fun pendingBalanceDeltasByAccount(): Map<Int, BigDecimal> {
        val pending = transactionDao.getPending()
        if (pending.isEmpty()) return emptyMap()
        val incomeByCategory = categoryDao.getAll().associate { it.id to it.isIncome }
        val deltas = mutableMapOf<Int, BigDecimal>()
        for (tx in pending) {
            val magnitude = tx.amount.toBigDecimalOrNull() ?: continue
            val signed = if (incomeByCategory[tx.categoryId] == true) magnitude else magnitude.negate()
            val contribution = when {
                tx.syncState == SyncState.DELETED && tx.serverId != null -> signed.negate()
                tx.syncState == SyncState.PENDING && tx.serverId == null -> signed
                else -> BigDecimal.ZERO
            }
            if (contribution.signum() != 0) {
                deltas[tx.accountId] = (deltas[tx.accountId] ?: BigDecimal.ZERO) + contribution
            }
        }
        return deltas
    }

    /**
     * The balance to send to the server for an account create/update: the account's
     * optimistic cached balance minus the effect of its own still-un-synced
     * transactions. Those transactions are pushed as separate ops and the server
     * applies them to the account itself, so baking their delta into the account
     * balance would double-count it (e.g. offline "create account 1000" + "spend
     * 100" must send 1000, not the cached 900, or the account ends at 800).
     */
    private suspend fun serverBalanceFor(account: AccountEntity): String {
        val contribution = pendingTxnContributionForAccount(account)
        if (contribution.signum() == 0) return account.balance
        val base = (account.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO) - contribution
        return base.toPlainString()
    }

    /**
     * Net balance effect of one account's still-un-synced transactions that the
     * server will independently apply once they drain — matched by local id (offline
     * account whose server id isn't assigned yet) or server id. Same rule as
     * [pendingBalanceDeltasByAccount]: a PENDING create adds its signed amount; a
     * PENDING delete removes it; a PENDING update is skipped (self-heals on next pull).
     */
    private suspend fun pendingTxnContributionForAccount(account: AccountEntity): BigDecimal {
        val pending = transactionDao.getPending()
        if (pending.isEmpty()) return BigDecimal.ZERO
        val incomeByCategory = categoryDao.getAll().associate { it.id to it.isIncome }
        var sum = BigDecimal.ZERO
        for (tx in pending) {
            val belongs = tx.accountLocalId == account.localId ||
                (account.serverId != null && tx.accountId == account.serverId)
            if (!belongs) continue
            val magnitude = tx.amount.toBigDecimalOrNull() ?: continue
            val signed = if (incomeByCategory[tx.categoryId] == true) magnitude else magnitude.negate()
            sum += when {
                tx.syncState == SyncState.DELETED && tx.serverId != null -> signed.negate()
                tx.syncState == SyncState.PENDING && tx.serverId == null -> signed
                else -> BigDecimal.ZERO
            }
        }
        return sum
    }

    private suspend fun upsertTransaction(dto: TransactionResponseDto) {
        val existing = transactionDao.getByServerId(dto.id)
        // Never clobber a row with un-pushed local changes (offline edit/delete):
        // the queued op owns it until it drains.
        if (existing != null && existing.syncState != SyncState.SYNCED) return
        val entity = TransactionEntity(
            localId = existing?.localId ?: 0,
            serverId = dto.id,
            accountId = dto.account.id,
            categoryId = dto.category.id,
            amount = dto.amount,
            transactionDate = dto.transactionDate,
            comment = dto.comment,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt,
            syncState = SyncState.SYNCED,
        )
        if (existing == null) transactionDao.insert(entity) else transactionDao.update(entity)
    }

    private fun TransactionEntity.toRequest(accountServerId: Int) = TransactionRequestDto(
        accountId = accountServerId,
        categoryId = categoryId,
        amount = amount,
        transactionDate = transactionDate,
        comment = comment,
    )

    private fun CategoryDto.toEntity() = CategoryEntity(
        id = id,
        name = name,
        emoji = emoji,
        isIncome = isIncome,
    )
}
