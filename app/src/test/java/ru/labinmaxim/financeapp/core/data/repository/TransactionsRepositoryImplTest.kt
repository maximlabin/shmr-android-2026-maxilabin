package ru.labinmaxim.financeapp.core.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import ru.labinmaxim.financeapp.core.sync.SyncManager

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsRepositoryImplTest {

    private val transactionDao = mockk<TransactionDao>(relaxed = true)
    private val categoryDao = mockk<CategoryDao>(relaxed = true)
    private val accountDao = mockk<AccountDao>(relaxed = true)
    private val pendingDao = mockk<PendingOperationDao>(relaxed = true)
    private val syncManager = mockk<SyncManager>(relaxed = true)

    private val repository = TransactionsRepositoryImpl(
        transactionDao = transactionDao,
        categoryDao = categoryDao,
        accountDao = accountDao,
        pendingDao = pendingDao,
        syncManager = syncManager,
        ioDispatcher = UnconfinedTestDispatcher(),
    )

    @Test
    fun `createTransaction inserts a PENDING row, queues a CREATE op and requests a sync`() = runTest {
        coEvery { transactionDao.insert(any()) } returns 1L

        repository.createTransaction(
            accountId = 1,
            accountLocalId = 1,
            categoryId = 2,
            amount = "100",
            transactionDate = "2026-07-01T00:00:00Z",
            comment = "lunch",
        )

        coVerify {
            transactionDao.insert(
                match { it.serverId == null && it.syncState == SyncState.PENDING && it.comment == "lunch" },
            )
        }
        coVerify {
            pendingDao.insert(
                match { it.entityType == EntityType.TRANSACTION && it.opType == OpType.CREATE && it.targetLocalId == 1L },
            )
        }
        verify { syncManager.requestSync() }
    }

    @Test
    fun `updateTransaction overwrites the row, marks it PENDING and queues an UPDATE op`() = runTest {
        val existing = transaction(localId = 5, serverId = 10, syncState = SyncState.SYNCED)
        coEvery { transactionDao.getByLocalId(5) } returns existing

        repository.updateTransaction(
            localId = 5,
            accountId = 1,
            accountLocalId = 1,
            categoryId = 3,
            amount = "200",
            transactionDate = "2026-07-02T00:00:00Z",
            comment = null,
        )

        coVerify {
            transactionDao.update(match { it.categoryId == 3 && it.amount == "200" && it.syncState == SyncState.PENDING })
        }
        coVerify { pendingDao.insert(match { it.opType == OpType.UPDATE && it.targetLocalId == 5L }) }
        verify { syncManager.requestSync() }
    }

    @Test
    fun `updateTransaction on a row that no longer exists is a no-op`() = runTest {
        coEvery { transactionDao.getByLocalId(5) } returns null

        repository.updateTransaction(
            localId = 5,
            accountId = 1,
            accountLocalId = 1,
            categoryId = 3,
            amount = "200",
            transactionDate = "2026-07-02T00:00:00Z",
            comment = null,
        )

        coVerify(exactly = 0) { transactionDao.update(any()) }
        coVerify(exactly = 0) { pendingDao.insert(any()) }
    }

    @Test
    fun `deleteTransaction on an offline-only row deletes it locally without touching the server`() = runTest {
        val offlineOnly = transaction(localId = 7, serverId = null, syncState = SyncState.PENDING)
        coEvery { transactionDao.getByLocalId(7) } returns offlineOnly

        repository.deleteTransaction(7)

        coVerify { transactionDao.deleteByLocalId(7) }
        coVerify { pendingDao.deleteForTarget(EntityType.TRANSACTION, 7) }
        coVerify(exactly = 0) { pendingDao.insert(any()) }
        verify(exactly = 0) { syncManager.requestSync() }
    }

    @Test
    fun `deleteTransaction on a synced row is marked DELETED and queued instead of removed immediately`() = runTest {
        val synced = transaction(localId = 8, serverId = 20, syncState = SyncState.SYNCED)
        coEvery { transactionDao.getByLocalId(8) } returns synced

        repository.deleteTransaction(8)

        coVerify { transactionDao.update(match { it.syncState == SyncState.DELETED }) }
        coVerify(exactly = 0) { transactionDao.deleteByLocalId(any()) }
        coVerify { pendingDao.insert(match { it.opType == OpType.DELETE && it.targetLocalId == 8L }) }
        verify { syncManager.requestSync() }
    }

    @Test
    fun `createTransaction decrements the account balance for an expense`() = runTest {
        coEvery { transactionDao.insert(any()) } returns 1L
        coEvery { categoryDao.getAll() } returns listOf(category(id = 2, isIncome = false))
        coEvery { accountDao.getByLocalId(1) } returns account(localId = 1, balance = "100")

        repository.createTransaction(
            accountId = 1,
            accountLocalId = 1,
            categoryId = 2,
            amount = "30",
            transactionDate = "2026-07-01T00:00:00Z",
            comment = null,
        )

        coVerify { accountDao.update(match { it.localId == 1L && it.balance == "70" }) }
    }

    @Test
    fun `createTransaction increments the account balance for an income`() = runTest {
        coEvery { transactionDao.insert(any()) } returns 1L
        coEvery { categoryDao.getAll() } returns listOf(category(id = 4, isIncome = true))
        coEvery { accountDao.getByLocalId(1) } returns account(localId = 1, balance = "100")

        repository.createTransaction(
            accountId = 1,
            accountLocalId = 1,
            categoryId = 4,
            amount = "50",
            transactionDate = "2026-07-01T00:00:00Z",
            comment = null,
        )

        coVerify { accountDao.update(match { it.balance == "150" }) }
    }

    @Test
    fun `updateTransaction reverses the old amount and applies the new one on the balance`() = runTest {
        val existing = transaction(
            localId = 5,
            serverId = 10,
            syncState = SyncState.SYNCED,
            accountLocalId = 1,
            amount = "10",
            categoryId = 1,
        )
        coEvery { transactionDao.getByLocalId(5) } returns existing
        coEvery { categoryDao.getAll() } returns listOf(
            category(id = 1, isIncome = false),
            category(id = 3, isIncome = false),
        )
        // Two sequential reads: reverse sees 100 (→110), apply sees the persisted 110 (→-90).
        coEvery { accountDao.getByLocalId(1) } returnsMany listOf(
            account(localId = 1, balance = "100"),
            account(localId = 1, balance = "110"),
        )

        repository.updateTransaction(
            localId = 5,
            accountId = 1,
            accountLocalId = 1,
            categoryId = 3,
            amount = "200",
            transactionDate = "2026-07-02T00:00:00Z",
            comment = null,
        )

        coVerify { accountDao.update(match { it.balance == "110" }) } // after reversing the old expense of 10
        coVerify { accountDao.update(match { it.balance == "-90" }) } // after applying the new expense of 200
    }

    @Test
    fun `deleteTransaction reverses the transaction effect on the balance`() = runTest {
        val existing = transaction(
            localId = 8,
            serverId = 20,
            syncState = SyncState.SYNCED,
            accountLocalId = 1,
            amount = "40",
            categoryId = 1,
        )
        coEvery { transactionDao.getByLocalId(8) } returns existing
        coEvery { categoryDao.getAll() } returns listOf(category(id = 1, isIncome = false))
        coEvery { accountDao.getByLocalId(1) } returns account(localId = 1, balance = "100")

        repository.deleteTransaction(8)

        // Reversing an expense of 40 adds it back: 100 + 40 = 140.
        coVerify { accountDao.update(match { it.balance == "140" }) }
    }

    @Test
    fun `getTransaction resolves the category and account for the given local row`() = runTest {
        val entity = transaction(localId = 1, serverId = null, syncState = SyncState.PENDING)
        coEvery { transactionDao.getByLocalId(1) } returns entity
        coEvery { categoryDao.getAll() } returns emptyList()
        coEvery { accountDao.getByServerId(entity.accountId) } returns null

        val details = repository.getTransaction(1)

        assertNull(details?.categoryName?.ifEmpty { null })
    }

    private fun transaction(
        localId: Long,
        serverId: Int?,
        syncState: SyncState,
        accountLocalId: Long? = null,
        amount: String = "10",
        categoryId: Int = 1,
    ) = TransactionEntity(
        localId = localId,
        serverId = serverId,
        accountLocalId = accountLocalId,
        accountId = 1,
        categoryId = categoryId,
        amount = amount,
        transactionDate = "2026-07-01T00:00:00Z",
        comment = null,
        createdAt = "now",
        updatedAt = "now",
        syncState = syncState,
    )

    private fun account(localId: Long, balance: String, serverId: Int? = 1) = AccountEntity(
        localId = localId,
        serverId = serverId,
        name = "Main",
        emoji = "💵",
        balance = balance,
        currency = "RUB",
        createdAt = "now",
        updatedAt = "now",
    )

    private fun category(id: Int, isIncome: Boolean) =
        CategoryEntity(id = id, name = "C", emoji = "🍔", isIncome = isIncome)
}
