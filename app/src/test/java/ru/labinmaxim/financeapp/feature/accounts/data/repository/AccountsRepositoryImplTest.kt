package ru.labinmaxim.financeapp.feature.accounts.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.sync.RemoteSync
import ru.labinmaxim.financeapp.core.sync.SyncManager

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsRepositoryImplTest {

    private val accountDao = mockk<AccountDao>(relaxed = true)
    private val pendingDao = mockk<PendingOperationDao>(relaxed = true)
    private val remoteSync = mockk<RemoteSync>(relaxed = true)
    private val syncManager = mockk<SyncManager>(relaxed = true)

    private val repository = AccountsRepositoryImpl(
        accountDao = accountDao,
        pendingDao = pendingDao,
        remoteSync = remoteSync,
        syncManager = syncManager,
        ioDispatcher = UnconfinedTestDispatcher(),
    )

    @Test
    fun `observeAccounts sums balances and formats the total using the first account's currency`() = runTest {
        val accounts = listOf(
            account(localId = 1, balance = "100.50", currency = "RUB"),
            account(localId = 2, balance = "49.50", currency = "RUB"),
        )
        coEvery { accountDao.observeAll() } returns flowOf(accounts)

        val data = repository.observeAccounts().first()

        assertEquals(2, data.items.size)
        assertEquals("150 ₽", data.totalText)
    }

    @Test
    fun `observeAccounts of an empty list totals to zero in the default currency`() = runTest {
        coEvery { accountDao.observeAll() } returns flowOf(emptyList())

        val data = repository.observeAccounts().first()

        assertEquals(emptyList<Any>(), data.items)
        assertEquals("0 ₽", data.totalText)
    }

    @Test
    fun `createAccount inserts a PENDING row, queues a CREATE op and requests a sync`() = runTest {
        coEvery { accountDao.insert(any()) } returns 1L

        repository.createAccount(name = "Cash", emoji = "💵", balance = "0", currency = "RUB")

        coVerify { accountDao.insert(match { it.serverId == null && it.syncState == SyncState.PENDING }) }
        coVerify { pendingDao.insert(match { it.entityType == EntityType.ACCOUNT && it.opType == OpType.CREATE }) }
        verify { syncManager.requestSync() }
    }

    @Test
    fun `deleteAccount that never reached the server is removed locally without queuing anything`() = runTest {
        coEvery { accountDao.getByLocalId(3) } returns account(localId = 3, serverId = null)

        repository.deleteAccount(3)

        coVerify { accountDao.deleteByLocalId(3) }
        coVerify { pendingDao.deleteForTarget(EntityType.ACCOUNT, 3) }
        coVerify(exactly = 0) { pendingDao.insert(any()) }
        verify(exactly = 0) { syncManager.requestSync() }
    }

    @Test
    fun `deleteAccount already on the server is soft-deleted and queued for sync`() = runTest {
        coEvery { accountDao.getByLocalId(4) } returns account(localId = 4, serverId = 40)

        repository.deleteAccount(4)

        coVerify { accountDao.update(match { it.syncState == SyncState.DELETED }) }
        coVerify(exactly = 0) { accountDao.deleteByLocalId(any()) }
        coVerify { pendingDao.insert(match { it.opType == OpType.DELETE && it.targetLocalId == 4L }) }
        verify { syncManager.requestSync() }
    }

    @Test
    fun `refresh delegates to RemoteSync for the current month`() = runTest {
        repository.refresh()

        coVerify { remoteSync.pullAll(startDate = any(), endDate = any()) }
    }

    private fun account(localId: Long, serverId: Int? = null, balance: String = "0", currency: String = "RUB") =
        AccountEntity(
            localId = localId,
            serverId = serverId,
            name = "Account $localId",
            emoji = "💵",
            balance = balance,
            currency = currency,
            createdAt = "now",
            updatedAt = "now",
        )
}
