package ru.labinmaxim.financeapp.feature.accounts.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.preferences.CurrencyStore
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.retryOn5xx
import ru.labinmaxim.financeapp.core.sync.RemoteSync
import ru.labinmaxim.financeapp.core.sync.SyncManager
import ru.labinmaxim.financeapp.core.util.CurrencyConverter
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

data class AccountsData(
    val items: List<Account>,
    val totalText: String,
)

/**
 * Offline-first access to accounts. Reads flow from Room; [refresh] pulls from
 * the network; mutations are applied optimistically to Room and queued for sync.
 */
interface AccountsRepository {
    fun observeAccounts(): Flow<AccountsData>
    suspend fun refresh()
    suspend fun getAccountDetails(localId: Long): AccountDetails?
    suspend fun getAllAccounts(): List<AccountDetails>
    suspend fun createAccount(name: String, emoji: String, balance: String, currency: String)
    suspend fun updateAccount(localId: Long, name: String, emoji: String, balance: String, currency: String)
    suspend fun deleteAccount(localId: Long)
}

class AccountsRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val pendingDao: PendingOperationDao,
    private val remoteSync: RemoteSync,
    private val syncManager: SyncManager,
    private val api: FinanceApi,
    private val currencyStore: CurrencyStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AccountsRepository {

    override fun observeAccounts(): Flow<AccountsData> =
        combine(accountDao.observeAll(), currencyStore.currency) { accounts, displayCurrency ->
            AccountsData(
                items = accounts.map { it.toDomain(displayCurrency) },
                totalText = formatConsolidatedTotal(accounts, displayCurrency),
            )
        }

    /**
     * Multi-currency net worth: every account's balance is converted to the user's chosen
     * [displayCurrency] and summed into one figure. Balances in a currency with no known
     * rate are grouped and appended as-is (e.g. "9 500 ₽  + 30 ¥") so nothing is dropped
     * silently; with all rates known this collapses to a single converted total.
     */
    private fun formatConsolidatedTotal(accounts: List<AccountEntity>, displayCurrency: String): String {
        if (accounts.isEmpty()) return formatMoney(BigDecimal.ZERO, displayCurrency)
        var converted = BigDecimal.ZERO
        val unconvertible = mutableMapOf<String, BigDecimal>()
        for (account in accounts) {
            val balance = account.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val inDisplay = CurrencyConverter.convert(balance, account.currency, displayCurrency)
            if (inDisplay != null) {
                converted += inDisplay
            } else {
                unconvertible[account.currency] = (unconvertible[account.currency] ?: BigDecimal.ZERO) + balance
            }
        }
        val total = formatMoney(converted, displayCurrency)
        if (unconvertible.isEmpty()) return total
        val rest = unconvertible.toSortedMap()
            .map { (currency, sum) -> formatMoney(sum, currency) }
            .joinToString("  ")
        return "$total  + $rest"
    }

    override suspend fun refresh() = withContext(ioDispatcher) {
        val today = LocalDate.now()
        remoteSync.pullAll(
            startDate = today.withDayOfMonth(1).toString(),
            endDate = today.toString(),
        )
    }

    override suspend fun getAccountDetails(localId: Long): AccountDetails? = withContext(ioDispatcher) {
        accountDao.getByLocalId(localId)?.toDetails()
    }

    override suspend fun getAllAccounts(): List<AccountDetails> = withContext(ioDispatcher) {
        accountDao.getAll().map { it.toDetails() }
    }

    override suspend fun createAccount(
        name: String,
        emoji: String,
        balance: String,
        currency: String,
    ) = withContext(ioDispatcher) {
        val now = Instant.now().toString()
        val localId = accountDao.insert(
            AccountEntity(
                serverId = null,
                name = name,
                emoji = emoji,
                balance = balance,
                currency = currency,
                createdAt = now,
                updatedAt = now,
                syncState = SyncState.PENDING,
            ),
        )
        enqueue(OpType.CREATE, localId)
        syncManager.requestSync()
    }

    override suspend fun updateAccount(
        localId: Long,
        name: String,
        emoji: String,
        balance: String,
        currency: String,
    ) = withContext(ioDispatcher) {
        val existing = accountDao.getByLocalId(localId) ?: return@withContext
        accountDao.update(
            existing.copy(
                name = name,
                emoji = emoji,
                balance = balance,
                currency = currency,
                updatedAt = Instant.now().toString(),
                syncState = SyncState.PENDING,
            ),
        )
        enqueue(OpType.UPDATE, localId)
        syncManager.requestSync()
    }

    override suspend fun deleteAccount(localId: Long) = withContext(ioDispatcher) {
        val existing = accountDao.getByLocalId(localId) ?: return@withContext
        if (existing.serverId == null) {
            // Never reached the server: drop it and any queued ops locally.
            pendingDao.deleteForTarget(EntityType.ACCOUNT, localId)
            accountDao.deleteByLocalId(localId)
        } else {
            // Flush the offline queue first so the server already reflects local
            // mutations — most importantly a just-deleted transaction on this account.
            // Otherwise the backend still "sees" that transaction and answers 409, and
            // the account can never be deleted even though it's empty locally.
            remoteSync.drainPendingOperations()
            // Account deletion is server-authoritative: the backend answers 409 when the
            // account still has transactions. Do it eagerly and let the failure propagate
            // to the caller (shown in the UI) instead of optimistically hiding the row —
            // otherwise a rejected delete leaves local and server state out of sync.
            retryOn5xx { api.deleteAccount(existing.serverId) }
            pendingDao.deleteForTarget(EntityType.ACCOUNT, localId)
            accountDao.deleteByLocalId(localId)
        }
    }

    private suspend fun enqueue(opType: OpType, targetLocalId: Long) {
        pendingDao.insert(
            PendingOperationEntity(
                entityType = EntityType.ACCOUNT,
                opType = opType,
                targetLocalId = targetLocalId,
                payloadJson = null,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    private fun AccountEntity.toDomain(displayCurrency: String) = Account(
        id = localId.toString(),
        title = name,
        subtitle = currency,
        createdAt = createdAt,
        trailTag = currency,
        trailText = formatMoney(balance, currency),
        emoji = emoji,
        convertedText = convertedEquivalent(displayCurrency),
    )

    /**
     * The account balance shown in the user's display currency (prefixed "≈"), or empty
     * when the account is already in that currency or its currency has no known rate.
     */
    private fun AccountEntity.convertedEquivalent(displayCurrency: String): String {
        if (currency == displayCurrency) return ""
        val balance = balance.toBigDecimalOrNull() ?: return ""
        val inDisplay = CurrencyConverter.convert(balance, currency, displayCurrency) ?: return ""
        return "≈ ${formatMoney(inDisplay, displayCurrency)}"
    }

    private fun AccountEntity.toDetails() = AccountDetails(
        localId = localId,
        serverId = serverId,
        name = name,
        emoji = emoji,
        balance = balance,
        currency = currency,
    )
}
