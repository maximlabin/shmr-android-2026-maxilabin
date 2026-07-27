package ru.labinmaxim.financeapp.feature.accounts.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.sync.RemoteSync
import ru.labinmaxim.financeapp.core.sync.SyncManager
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
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AccountsRepository {

    override fun observeAccounts(): Flow<AccountsData> =
        accountDao.observeAll().map { accounts ->
            val currency = accounts.firstOrNull()?.currency ?: DEFAULT_CURRENCY
            val total = accounts.sumOf { it.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO }
            AccountsData(
                items = accounts.map { it.toDomain() },
                totalText = formatMoney(total, currency),
            )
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
            accountDao.update(existing.copy(syncState = SyncState.DELETED))
            enqueue(OpType.DELETE, localId)
            syncManager.requestSync()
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

    private fun AccountEntity.toDomain() = Account(
        id = localId.toString(),
        title = name,
        subtitle = currency,
        createdAt = createdAt,
        trailTag = currency,
        trailText = formatMoney(balance, currency),
        emoji = emoji,
    )

    private fun AccountEntity.toDetails() = AccountDetails(
        localId = localId,
        serverId = serverId,
        name = name,
        emoji = emoji,
        balance = balance,
        currency = currency,
    )

    private companion object {
        const val DEFAULT_CURRENCY = "RUB"
    }
}
