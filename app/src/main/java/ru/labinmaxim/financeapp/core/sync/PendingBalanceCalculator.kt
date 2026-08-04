package ru.labinmaxim.financeapp.core.sync

import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Computes how still-un-synced (offline) transactions should adjust account balances.
 * Extracted from [RemoteSync] so the balance math stays small and unit-testable.
 *
 * Shared rule for one PENDING transaction's signed effect (see [signedContribution]):
 * - a PENDING create (no serverId) → the server balance doesn't know it yet, so add it;
 * - a PENDING delete (DELETED, has serverId) → the server balance still counts it, so subtract it;
 * - a PENDING update → skipped: reconstructing (new − old) needs the old amount the row no
 *   longer holds; it self-heals once the update drains and the next pull reflects it.
 */
@Singleton
class PendingBalanceCalculator @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
) {

    /**
     * Net balance effect of still-un-synced transactions, keyed by account server id.
     * Re-applied on pull so an optimistic offline add/delete isn't reverted before its
     * transaction reaches the server.
     */
    suspend fun deltasByAccount(): Map<Int, BigDecimal> {
        val pending = transactionDao.getPending()
        if (pending.isEmpty()) return emptyMap()
        val incomeByCategory = incomeByCategory()
        val deltas = mutableMapOf<Int, BigDecimal>()
        for (tx in pending) {
            val contribution = tx.signedContribution(incomeByCategory)
            if (contribution.signum() != 0) {
                deltas[tx.accountId] = (deltas[tx.accountId] ?: BigDecimal.ZERO) + contribution
            }
        }
        return deltas
    }

    /**
     * The BASE balance to send to the server for an account create/update: the account's
     * optimistic cached balance minus the effect of its own still-un-synced transactions.
     * Those are pushed as separate ops and the server applies them to the account itself,
     * so baking their delta into the account balance would double-count it (e.g. offline
     * "create account 1000" + "spend 100" must send 1000, not the cached 900).
     */
    suspend fun serverBalanceFor(account: AccountEntity): String {
        val contribution = contributionForAccount(account)
        if (contribution.signum() == 0) return account.balance
        val base = (account.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO) - contribution
        return base.toPlainString()
    }

    /**
     * Net balance effect of one account's still-un-synced transactions — matched by local id
     * (offline account whose server id isn't assigned yet) or server id.
     */
    private suspend fun contributionForAccount(account: AccountEntity): BigDecimal {
        val pending = transactionDao.getPending()
        if (pending.isEmpty()) return BigDecimal.ZERO
        val incomeByCategory = incomeByCategory()
        var sum = BigDecimal.ZERO
        for (tx in pending) {
            if (tx.belongsTo(account)) sum += tx.signedContribution(incomeByCategory)
        }
        return sum
    }

    private suspend fun incomeByCategory(): Map<Int, Boolean> =
        categoryDao.getAll().associate { it.id to it.isIncome }

    private fun TransactionEntity.belongsTo(account: AccountEntity): Boolean =
        accountLocalId == account.localId ||
            (account.serverId != null && accountId == account.serverId)

    /** Signed balance effect of this pending transaction, or zero if it doesn't apply (see class doc). */
    private fun TransactionEntity.signedContribution(incomeByCategory: Map<Int, Boolean>): BigDecimal {
        val magnitude = amount.toBigDecimalOrNull() ?: return BigDecimal.ZERO
        val signed = if (incomeByCategory[categoryId] == true) magnitude else magnitude.negate()
        return when {
            syncState == SyncState.DELETED && serverId != null -> signed.negate()
            syncState == SyncState.PENDING && serverId == null -> signed
            else -> BigDecimal.ZERO
        }
    }
}
