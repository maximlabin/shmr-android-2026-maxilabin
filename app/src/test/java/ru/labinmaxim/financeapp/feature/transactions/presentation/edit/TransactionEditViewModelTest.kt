package ru.labinmaxim.financeapp.feature.transactions.presentation.edit

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.labinmaxim.financeapp.core.data.repository.CategoriesRepository
import ru.labinmaxim.financeapp.core.data.repository.TransactionsRepository
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.domain.model.TransactionDetails
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import ru.labinmaxim.financeapp.testutil.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val transactionsRepository = mockk<TransactionsRepository>()
    private val categoriesRepository = mockk<CategoriesRepository>()
    private val accountsRepository = mockk<AccountsRepository>()

    private val category = Category(id = 1, name = "Food", emoji = "🍔", isIncome = false)
    private val account = AccountDetails(localId = 1, serverId = 10, name = "Cash", emoji = "💵", balance = "0", currency = "RUB")

    private fun viewModel(transactionLocalId: Long? = null) = TransactionEditViewModel(
        isIncome = false,
        transactionLocalId = transactionLocalId,
        transactionsRepository = transactionsRepository,
        categoriesRepository = categoriesRepository,
        accountsRepository = accountsRepository,
    )

    @Test
    fun `add mode loads an empty, non-editable form with the picker options`() = runTest {
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)

        val vm = viewModel()

        vm.uiState.test {
            val state = awaitItem() as TransactionEditUiState.Content
            assertEquals(false, state.isEdit)
            assertEquals("", state.amount)
            assertEquals(category, state.selectedCategory)
            assertEquals(account, state.selectedAccount)
            assertTrue(!state.canSave) // blank amount
        }
    }

    @Test
    fun `edit mode preselects the transaction's own category and account`() = runTest {
        val details = TransactionDetails(
            localId = 5,
            serverId = 50,
            accountLocalId = 1,
            accountId = 10,
            accountName = "Cash",
            currency = "RUB",
            categoryId = 1,
            categoryName = "Food",
            categoryEmoji = "🍔",
            isIncome = false,
            amount = "250",
            transactionDate = "2026-07-01T12:00:00Z",
            comment = "Lunch",
        )
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)
        coEvery { transactionsRepository.getTransaction(5) } returns details

        val vm = viewModel(transactionLocalId = 5)

        vm.uiState.test {
            val state = awaitItem() as TransactionEditUiState.Content
            assertTrue(state.isEdit)
            assertEquals("250", state.amount)
            assertEquals("Lunch", state.comment)
            assertEquals(category, state.selectedCategory)
            assertEquals(account, state.selectedAccount)
        }
    }

    @Test
    fun `edit mode surfaces an Error state when the transaction can no longer be found`() = runTest {
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)
        coEvery { transactionsRepository.getTransaction(5) } returns null

        val vm = viewModel(transactionLocalId = 5)

        vm.uiState.test {
            assertTrue(awaitItem() is TransactionEditUiState.Error)
        }
    }

    @Test
    fun `load failure surfaces an Error state`() = runTest {
        coEvery { categoriesRepository.getCategories(false) } throws IOException("offline")

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is TransactionEditUiState.Error)
        }
    }

    @Test
    fun `onSave creates the transaction and emits done`() = runTest {
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)
        coEvery {
            transactionsRepository.createTransaction(
                accountId = any(),
                accountLocalId = any(),
                categoryId = any(),
                amount = any(),
                transactionDate = any(),
                comment = any(),
            )
        } returns Unit

        val vm = viewModel()
        vm.onAmountChange("100")

        vm.done.test {
            vm.onSave()
            awaitItem()
        }

        coVerify {
            transactionsRepository.createTransaction(
                accountId = 10,
                accountLocalId = 1,
                categoryId = 1,
                amount = "100",
                transactionDate = any(),
                comment = null,
            )
        }
    }

    @Test
    fun `onSave with a blank amount is a no-op`() = runTest {
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)

        val vm = viewModel()
        vm.onSave()

        coVerify(exactly = 0) { transactionsRepository.createTransaction(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `onDelete removes the transaction and emits done`() = runTest {
        val details = TransactionDetails(
            localId = 5,
            serverId = 50,
            accountLocalId = 1,
            accountId = 10,
            accountName = "Cash",
            currency = "RUB",
            categoryId = 1,
            categoryName = "Food",
            categoryEmoji = "🍔",
            isIncome = false,
            amount = "250",
            transactionDate = "2026-07-01T12:00:00Z",
            comment = null,
        )
        coEvery { categoriesRepository.getCategories(false) } returns listOf(category)
        coEvery { accountsRepository.getAllAccounts() } returns listOf(account)
        coEvery { transactionsRepository.getTransaction(5) } returns details
        coEvery { transactionsRepository.deleteTransaction(5) } returns Unit

        val vm = viewModel(transactionLocalId = 5)

        vm.done.test {
            vm.onDelete()
            awaitItem()
        }

        coVerify { transactionsRepository.deleteTransaction(5) }
    }
}
