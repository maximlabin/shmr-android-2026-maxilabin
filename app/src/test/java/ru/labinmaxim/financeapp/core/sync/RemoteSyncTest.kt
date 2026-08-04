package ru.labinmaxim.financeapp.core.sync

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.dto.AccountBriefDto
import ru.labinmaxim.financeapp.core.network.dto.AccountDto
import ru.labinmaxim.financeapp.core.network.dto.CategoryDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteSyncTest {

    private val api = mockk<FinanceApi>()
    private val accountDao = mockk<AccountDao>(relaxed = true)
    private val transactionDao = mockk<TransactionDao>(relaxed = true)
    private val categoryDao = mockk<CategoryDao>(relaxed = true)
    private val pendingDao = mockk<PendingOperationDao>(relaxed = true)
    private val balanceCalculator = PendingBalanceCalculator(transactionDao, categoryDao)

    private val sync = RemoteSync(
        api = api,
        accountDao = accountDao,
        transactionDao = transactionDao,
        categoryDao = categoryDao,
        pendingDao = pendingDao,
        balanceCalculator = balanceCalculator,
        ioDispatcher = UnconfinedTestDispatcher(),
    )

    // region drainPendingOperations - happy paths

    @Test
    fun `drainPendingOperations with empty queue returns true and never calls the api`() = runTest {
        coEvery { pendingDao.getAllOrdered() } returns emptyList()

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify(exactly = 0) { api.createTransaction(any()) }
    }

    @Test
    fun `drainPendingOperations CREATE transaction stores the returned serverId and drops the op`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.createTransaction(any()) } returns TransactionDto(
            id = 42,
            accountId = local.accountId,
            categoryId = local.categoryId,
            amount = local.amount,
            transactionDate = local.transactionDate,
            createdAt = local.createdAt,
            updatedAt = local.updatedAt,
        )

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { transactionDao.update(match { it.serverId == 42 && it.syncState == SyncState.SYNCED }) }
        coVerify { pendingDao.deleteByLocalId(op.localId) }
    }

    @Test
    fun `drainPendingOperations CREATE transaction with a missing local row is skipped but the op is still removed`() =
        runTest {
            val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
            coEvery { pendingDao.getAllOrdered() } returns listOf(op)
            coEvery { transactionDao.getByLocalId(1) } returns null

            val result = sync.drainPendingOperations()

            assertTrue(result)
            coVerify(exactly = 0) { api.createTransaction(any()) }
            coVerify { pendingDao.deleteByLocalId(op.localId) }
        }

    @Test
    fun `drainPendingOperations UPDATE transaction pushes the change and marks it synced`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.UPDATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = 10)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.updateTransaction(10, any()) } returns mockk(relaxed = true)

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { api.updateTransaction(10, any()) }
        coVerify { transactionDao.update(match { it.syncState == SyncState.SYNCED }) }
    }

    @Test
    fun `drainPendingOperations DELETE transaction removes the row after telling the server`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.DELETE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = 10)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.deleteTransaction(10) } returns Unit

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { api.deleteTransaction(10) }
        coVerify { transactionDao.deleteByLocalId(1) }
    }

    @Test
    fun `drainPendingOperations CREATE account stores the returned serverId`() = runTest {
        val op = pendingOp(EntityType.ACCOUNT, OpType.CREATE, targetLocalId = 5)
        val local = accountEntity(localId = 5, serverId = null)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { accountDao.getByLocalId(5) } returns local
        coEvery { api.createAccount(any()) } returns AccountDto(
            id = 99,
            userId = 1,
            name = local.name,
            emoji = local.emoji,
            balance = local.balance,
            currency = local.currency,
            createdAt = local.createdAt,
            updatedAt = local.updatedAt,
        )

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { accountDao.update(match { it.serverId == 99 && it.syncState == SyncState.SYNCED }) }
    }

    @Test
    fun `drainPendingOperations CREATE account sends the base balance without its pending transactions`() = runTest {
        // Offline: account created with 1000, then a 100 expense drops the cached
        // balance to 900. The account create must send 1000 (the base); the expense's
        // own op then applies -100 server-side, so double-counting can't happen.
        val op = pendingOp(EntityType.ACCOUNT, OpType.CREATE, targetLocalId = 5)
        val account = accountEntity(localId = 5, serverId = null).copy(balance = "900")
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { accountDao.getByLocalId(5) } returns account
        coEvery { transactionDao.getPending() } returns listOf(
            transactionEntity(localId = 1, serverId = null, amount = "100", accountLocalId = 5)
                .copy(categoryId = 5, syncState = SyncState.PENDING),
        )
        coEvery { categoryDao.getAll() } returns listOf(
            CategoryEntity(id = 5, name = "Food", emoji = "🍔", isIncome = false),
        )
        coEvery { api.createAccount(any()) } returns AccountDto(
            id = 99,
            userId = 1,
            name = account.name,
            emoji = account.emoji,
            balance = "1000",
            currency = account.currency,
            createdAt = account.createdAt,
            updatedAt = account.updatedAt,
        )

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { api.createAccount(match { it.balance == "1000" }) }
    }

    // endregion

    // region drainPendingOperations - failure handling

    @Test
    fun `drainPendingOperations stops and keeps the op when the network is unreachable`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.createTransaction(any()) } throws IOException("no network")

        val result = sync.drainPendingOperations()

        assertFalse(result)
        coVerify(exactly = 0) { pendingDao.deleteByLocalId(any()) }
    }

    @Test
    fun `drainPendingOperations drops a poison op rejected by the server and keeps going`() = runTest {
        val rejected = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val ok = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 2)
        val rejectedEntity = transactionEntity(localId = 1, serverId = null, amount = "10")
        val okEntity = transactionEntity(localId = 2, serverId = null, amount = "20")
        val httpException = HttpException(
            Response.error<Any>(400, "bad request".toResponseBody("text/plain".toMediaType())),
        )
        coEvery { pendingDao.getAllOrdered() } returns listOf(rejected, ok)
        coEvery { transactionDao.getByLocalId(1) } returns rejectedEntity
        coEvery { transactionDao.getByLocalId(2) } returns okEntity
        coEvery { api.createTransaction(match { it.amount == "10" }) } throws httpException
        coEvery { api.createTransaction(match { it.amount == "20" }) } returns TransactionDto(
            id = 7,
            accountId = okEntity.accountId,
            categoryId = okEntity.categoryId,
            amount = okEntity.amount,
            transactionDate = okEntity.transactionDate,
            createdAt = okEntity.createdAt,
            updatedAt = okEntity.updatedAt,
        )

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { pendingDao.deleteByLocalId(rejected.localId) }
        coVerify { pendingDao.deleteByLocalId(ok.localId) }
        coVerify { transactionDao.update(match { it.localId == 2L && it.serverId == 7 }) }
    }

    @Test
    fun `drainPendingOperations removes the orphaned local row when a CREATE is permanently rejected`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null)
        val badRequest = HttpException(
            Response.error<Any>(400, "bad request".toResponseBody("text/plain".toMediaType())),
        )
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.createTransaction(any()) } throws badRequest

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { pendingDao.deleteByLocalId(op.localId) }
        // The row must not linger as a forever-PENDING orphan.
        coVerify { transactionDao.deleteByLocalId(1) }
    }

    @Test
    fun `drainPendingOperations keeps the op and stops on a 401 instead of dropping it`() = runTest {
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null)
        val unauthorized = HttpException(
            Response.error<Any>(401, "unauthorized".toResponseBody("text/plain".toMediaType())),
        )
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { api.createTransaction(any()) } throws unauthorized

        val result = sync.drainPendingOperations()

        assertFalse(result)
        coVerify(exactly = 0) { pendingDao.deleteByLocalId(any()) }
    }

    @Test
    fun `drainPendingOperations retries a 5xx on a CREATE and then succeeds`() = runTest {
        // A dispatcher bound to this test's scheduler so retryOn5xx's delay is virtualized.
        val scopedSync = RemoteSync(
            api = api,
            accountDao = accountDao,
            transactionDao = transactionDao,
            categoryDao = categoryDao,
            pendingDao = pendingDao,
            balanceCalculator = balanceCalculator,
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null)
        val serverError = HttpException(
            Response.error<Any>(500, "boom".toResponseBody("text/plain".toMediaType())),
        )
        val created = TransactionDto(
            id = 42,
            accountId = local.accountId,
            categoryId = local.categoryId,
            amount = local.amount,
            transactionDate = local.transactionDate,
            createdAt = local.createdAt,
            updatedAt = local.updatedAt,
        )
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        // Throw a 5xx on the first attempt, succeed on the retry.
        coEvery { api.createTransaction(any()) } throws serverError andThen created

        val result = scopedSync.drainPendingOperations()

        assertTrue(result)
        coVerify(exactly = 2) { api.createTransaction(any()) } // one 5xx + one success
        coVerify { transactionDao.update(match { it.serverId == 42 && it.syncState == SyncState.SYNCED }) }
    }

    @Test
    fun `drainPendingOperations remaps an offline account's server id onto its transaction`() = runTest {
        // Transaction created against an account that had no serverId yet (accountId = 0),
        // linked to it via accountLocalId. By drain time the account has synced (serverId 99).
        val op = pendingOp(EntityType.TRANSACTION, OpType.CREATE, targetLocalId = 1)
        val local = transactionEntity(localId = 1, serverId = null, accountId = 0, accountLocalId = 5)
        coEvery { pendingDao.getAllOrdered() } returns listOf(op)
        coEvery { transactionDao.getByLocalId(1) } returns local
        coEvery { accountDao.getByLocalId(5) } returns accountEntity(localId = 5, serverId = 99)
        coEvery { api.createTransaction(match { it.accountId == 99 }) } returns TransactionDto(
            id = 7,
            accountId = 99,
            categoryId = local.categoryId,
            amount = local.amount,
            transactionDate = local.transactionDate,
            createdAt = local.createdAt,
            updatedAt = local.updatedAt,
        )

        val result = sync.drainPendingOperations()

        assertTrue(result)
        coVerify { api.createTransaction(match { it.accountId == 99 }) }
        coVerify { transactionDao.update(match { it.serverId == 7 && it.accountId == 99 }) }
    }

    // endregion

    // region pullAll

    @Test
    fun `pullAll inserts accounts categories and transactions that are new locally`() = runTest {
        val accountDto = AccountDto(
            id = 1,
            userId = 1,
            name = "Main",
            balance = "100",
            currency = "RUB",
            createdAt = "now",
            updatedAt = "now",
        )
        val categoryDto = CategoryDto(id = 1, name = "Food", emoji = "🍔", isIncome = false)
        val txDto = TransactionResponseDto(
            id = 1,
            account = AccountBriefDto(id = 1, name = "Main", emoji = "💵", balance = "100", currency = "RUB"),
            category = categoryDto,
            amount = "50",
            transactionDate = "2026-07-01",
            createdAt = "now",
            updatedAt = "now",
        )
        coEvery { api.getAccounts() } returns listOf(accountDto)
        coEvery { api.getCategories() } returns listOf(categoryDto)
        coEvery { accountDao.getByServerId(1) } returns null
        coEvery { transactionDao.getByServerId(1) } returns null
        coEvery { api.getTransactionsForPeriod(1, "2026-07-01", "2026-07-31") } returns listOf(txDto)

        sync.pullAll("2026-07-01", "2026-07-31")

        coVerify { accountDao.insert(match { it.serverId == 1 && it.syncState == SyncState.SYNCED }) }
        coVerify { categoryDao.upsertAll(match { it.single().id == 1 }) }
        coVerify { transactionDao.insert(match { it.serverId == 1 && it.syncState == SyncState.SYNCED }) }
    }

    @Test
    fun `pullAll leaves a locally PENDING account untouched instead of overwriting its offline edit`() = runTest {
        val serverDto = AccountDto(
            id = 1,
            userId = 1,
            name = "Server name",
            balance = "999",
            currency = "RUB",
            createdAt = "now",
            updatedAt = "later",
        )
        coEvery { api.getAccounts() } returns listOf(serverDto)
        coEvery { api.getCategories() } returns emptyList()
        coEvery { api.getTransactionsForPeriod(any(), any(), any()) } returns emptyList()
        coEvery { accountDao.getSynced() } returns emptyList()
        coEvery { accountDao.getByServerId(1) } returns
            accountEntity(localId = 9, serverId = 1).copy(syncState = SyncState.PENDING)

        sync.pullAll("2026-07-01", "2026-07-31")

        // Un-pushed local edit must survive the pull.
        coVerify(exactly = 0) { accountDao.update(any()) }
        coVerify(exactly = 0) { accountDao.insert(any()) }
    }

    @Test
    fun `pullAll deletes a synced transaction the server no longer returns for the range`() = runTest {
        coEvery { api.getAccounts() } returns listOf(
            AccountDto(
                id = 1,
                userId = 1,
                name = "Main",
                balance = "0",
                currency = "RUB",
                createdAt = "now",
                updatedAt = "now",
            ),
        )
        coEvery { api.getCategories() } returns emptyList()
        coEvery { accountDao.getSynced() } returns emptyList()
        coEvery { accountDao.getByServerId(1) } returns null
        coEvery { api.getTransactionsForPeriod(1, "2026-07-01", "2026-07-31") } returns emptyList()
        coEvery { transactionDao.getSyncedInRange("2026-07-01", "2026-07-31") } returns
            listOf(transactionEntity(localId = 5, serverId = 77))

        sync.pullAll("2026-07-01", "2026-07-31")

        coVerify { transactionDao.deleteByLocalId(5) }
    }

    @Test
    fun `pullAll re-applies a pending create delta so the optimistic balance survives the pull`() = runTest {
        coEvery { api.getAccounts() } returns listOf(
            AccountDto(
                id = 1,
                userId = 1,
                name = "Main",
                balance = "100",
                currency = "RUB",
                createdAt = "now",
                updatedAt = "now",
            ),
        )
        coEvery { api.getCategories() } returns emptyList()
        coEvery { api.getTransactionsForPeriod(any(), any(), any()) } returns emptyList()
        coEvery { accountDao.getSynced() } returns emptyList()
        coEvery { accountDao.getByServerId(1) } returns null
        // One un-synced expense of 30 on account 1 (category 5 = expense).
        coEvery { transactionDao.getPending() } returns listOf(
            transactionEntity(localId = 1, serverId = null, amount = "30", accountId = 1)
                .copy(categoryId = 5, syncState = SyncState.PENDING),
        )
        coEvery { categoryDao.getAll() } returns listOf(
            CategoryEntity(id = 5, name = "Food", emoji = "🍔", isIncome = false),
        )

        sync.pullAll("2026-07-01", "2026-07-31")

        // Server balance 100 minus the still-pending expense 30 → 70, not the raw server 100.
        coVerify { accountDao.insert(match { it.serverId == 1 && it.balance == "70" }) }
    }

    @Test
    fun `pullAll updates an account already cached locally instead of inserting a duplicate`() = runTest {
        val accountDto = AccountDto(
            id = 1,
            userId = 1,
            name = "Main renamed",
            balance = "150",
            currency = "RUB",
            createdAt = "now",
            updatedAt = "later",
        )
        coEvery { api.getAccounts() } returns listOf(accountDto)
        coEvery { api.getCategories() } returns emptyList()
        coEvery { accountDao.getByServerId(1) } returns accountEntity(localId = 9, serverId = 1)
        coEvery { api.getTransactionsForPeriod(any(), any(), any()) } returns emptyList()

        sync.pullAll("2026-07-01", "2026-07-31")

        coVerify(exactly = 0) { accountDao.insert(any()) }
        coVerify { accountDao.update(match { it.localId == 9L && it.name == "Main renamed" }) }
    }

    // endregion

    private fun pendingOp(entityType: EntityType, opType: OpType, targetLocalId: Long, localId: Long = targetLocalId) =
        PendingOperationEntity(
            localId = localId,
            entityType = entityType,
            opType = opType,
            targetLocalId = targetLocalId,
            createdAt = 0L,
        )

    private fun transactionEntity(
        localId: Long,
        serverId: Int?,
        amount: String = "10",
        accountId: Int = 1,
        accountLocalId: Long? = null,
    ) = TransactionEntity(
        localId = localId,
        serverId = serverId,
        accountLocalId = accountLocalId,
        accountId = accountId,
        categoryId = 1,
        amount = amount,
        transactionDate = "2026-07-01",
        createdAt = "now",
        updatedAt = "now",
    )

    private fun accountEntity(localId: Long, serverId: Int?) = AccountEntity(
        localId = localId,
        serverId = serverId,
        name = "Main",
        emoji = "💵",
        balance = "100",
        currency = "RUB",
        createdAt = "now",
        updatedAt = "now",
    )
}
