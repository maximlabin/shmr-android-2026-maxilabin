package ru.labinmaxim.financeapp.feature.accounts.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.preferences.CurrencyStore
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.sync.RemoteSync
import ru.labinmaxim.financeapp.core.sync.SyncManager

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsRepositoryImplTest {

    private val accountDao = mockk<AccountDao>(relaxed = true)
    private val pendingDao = mockk<PendingOperationDao>(relaxed = true)
    private val remoteSync = mockk<RemoteSync>(relaxed = true)
    private val syncManager = mockk<SyncManager>(relaxed = true)
    private val api = mockk<FinanceApi>(relaxed = true)
    private val displayCurrency = MutableStateFlow("RUB")
    private val currencyStore = mockk<CurrencyStore>().apply {
        every { currency } returns displayCurrency
    }

    private val repository = AccountsRepositoryImpl(
        accountDao = accountDao,
        pendingDao = pendingDao,
        remoteSync = remoteSync,
        syncManager = syncManager,
        api = api,
        currencyStore = currencyStore,
        ioDispatcher = UnconfinedTestDispatcher(),
    )

    @Test
    fun `observeAccounts sums balances of a single currency into one total`() = runTest {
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
    fun `observeAccounts consolidates every currency into the display currency`() = runTest {
        val accounts = listOf(
            account(localId = 1, balance = "100", currency = "RUB"),
            account(localId = 2, balance = "50", currency = "USD"),
        )
        coEvery { accountDao.observeAll() } returns flowOf(accounts)

        val data = repository.observeAccounts().first()

        // 100 ₽ + 50 $ * 90 = 4 600 ₽, summed into one figure in the display currency.
        assertEquals("4 600 ₽", data.totalText)
    }

    @Test
    fun `observeAccounts shows a foreign account's balance converted to the display currency`() = runTest {
        val accounts = listOf(account(localId = 2, balance = "50", currency = "USD"))
        coEvery { accountDao.observeAll() } returns flowOf(accounts)

        val data = repository.observeAccounts().first()

        // Native balance kept, display-currency equivalent shown underneath.
        assertEquals("50 $", data.items.single().trailText)
        assertEquals("≈ 4 500 ₽", data.items.single().convertedText)
    }

    @Test
    fun `observeAccounts leaves an account already in the display currency without an equivalent`() = runTest {
        val accounts = listOf(account(localId = 1, balance = "100", currency = "RUB"))
        coEvery { accountDao.observeAll() } returns flowOf(accounts)

        val data = repository.observeAccounts().first()

        assertEquals("", data.items.single().convertedText)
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
    fun `deleteAccount already on the server deletes it via the api then drops the local row`() = runTest {
        coEvery { accountDao.getByLocalId(4) } returns account(localId = 4, serverId = 40)

        repository.deleteAccount(4)

        coVerify { api.deleteAccount(40) }
        coVerify { accountDao.deleteByLocalId(4) }
        coVerify(exactly = 0) { accountDao.update(match { it.syncState == SyncState.DELETED }) }
        coVerify(exactly = 0) { pendingDao.insert(any()) }
    }

    @Test
    fun `deleteAccount surfaces a 409 and leaves the account untouched (not hidden)`() = runTest {
        coEvery { accountDao.getByLocalId(4) } returns account(localId = 4, serverId = 40)
        val conflict = HttpException(
            Response.error<Any>(409, "conflict".toResponseBody("text/plain".toMediaType())),
        )
        coEvery { api.deleteAccount(40) } throws conflict

        val error = runCatching { repository.deleteAccount(4) }.exceptionOrNull()

        assertTrue(error is HttpException)
        // The account must not be hidden or removed on a rejected delete.
        coVerify(exactly = 0) { accountDao.deleteByLocalId(any()) }
        coVerify(exactly = 0) { accountDao.update(any()) }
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
