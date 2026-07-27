package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import ru.labinmaxim.financeapp.testutil.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class AccountEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val accountsRepository = mockk<AccountsRepository>()

    private fun viewModel(accountLocalId: Long? = null) = AccountEditViewModel(
        accountLocalId = accountLocalId,
        accountsRepository = accountsRepository,
    )

    @Test
    fun `add mode loads a blank, non-editable form with sensible defaults`() = runTest {
        val vm = viewModel()

        vm.uiState.test {
            val state = awaitItem() as AccountEditUiState.Content
            assertFalse(state.isEdit)
            assertEquals("", state.name)
            assertEquals("0", state.balance)
            assertFalse(state.canSave) // blank name
        }
    }

    @Test
    fun `edit mode loads the existing account's fields`() = runTest {
        val details = AccountDetails(localId = 3, serverId = 30, name = "Cash", emoji = "💵", balance = "500", currency = "RUB")
        coEvery { accountsRepository.getAccountDetails(3) } returns details

        val vm = viewModel(accountLocalId = 3)

        vm.uiState.test {
            val state = awaitItem() as AccountEditUiState.Content
            assertTrue(state.isEdit)
            assertEquals("Cash", state.name)
            assertEquals("500", state.balance)
        }
    }

    @Test
    fun `edit mode surfaces an Error state when the account can no longer be found`() = runTest {
        coEvery { accountsRepository.getAccountDetails(3) } returns null

        val vm = viewModel(accountLocalId = 3)

        vm.uiState.test {
            assertTrue(awaitItem() is AccountEditUiState.Error)
        }
    }

    @Test
    fun `onSave creates the account and emits done`() = runTest {
        coEvery { accountsRepository.createAccount(any(), any(), any(), any()) } returns Unit

        val vm = viewModel()
        vm.onNameChange("Cash")
        vm.onBalanceChange("100")

        vm.done.test {
            vm.onSave()
            awaitItem()
        }

        coVerify { accountsRepository.createAccount(name = "Cash", emoji = any(), balance = "100", currency = any()) }
    }

    @Test
    fun `onSave with a blank name is a no-op`() = runTest {
        val vm = viewModel()

        vm.onSave()

        coVerify(exactly = 0) { accountsRepository.createAccount(any(), any(), any(), any()) }
    }

    @Test
    fun `onSave failure surfaces an Error state instead of crashing`() = runTest {
        coEvery { accountsRepository.createAccount(any(), any(), any(), any()) } throws IOException("offline")

        val vm = viewModel()
        vm.onNameChange("Cash")

        vm.uiState.test {
            awaitItem() // initial Content
            vm.onSave()
            assertTrue(awaitItem() is AccountEditUiState.Error)
        }
    }

    @Test
    fun `onDelete removes the account and emits done`() = runTest {
        val details = AccountDetails(localId = 3, serverId = 30, name = "Cash", emoji = "💵", balance = "500", currency = "RUB")
        coEvery { accountsRepository.getAccountDetails(3) } returns details
        coEvery { accountsRepository.deleteAccount(3) } returns Unit

        val vm = viewModel(accountLocalId = 3)

        vm.done.test {
            vm.onDelete()
            awaitItem()
        }

        coVerify { accountsRepository.deleteAccount(3) }
    }
}
