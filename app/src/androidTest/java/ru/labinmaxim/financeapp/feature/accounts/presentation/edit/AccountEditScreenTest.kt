package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsData
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

/**
 * Screen-level UI tests for [AccountEditScreen]. Drives the real [AccountEditViewModel]
 * with a hand-built fake repository (no Hilt), covering the add, edit and load-error
 * states the screen renders.
 */
class AccountEditScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /** Minimal in-memory [AccountsRepository]; only the reads the screen needs are meaningful. */
    private class FakeAccountsRepository(
        private val details: AccountDetails? = null,
        private val failOnLoad: Boolean = false,
    ) : AccountsRepository {
        override fun observeAccounts(): Flow<AccountsData> = flowOf(AccountsData(emptyList(), ""))
        override suspend fun refresh() = Unit
        override suspend fun getAccountDetails(localId: Long): AccountDetails? {
            if (failOnLoad) error("load failed")
            return details
        }
        override suspend fun getAllAccounts(): List<AccountDetails> = emptyList()
        override suspend fun createAccount(name: String, emoji: String, balance: String, currency: String) = Unit
        override suspend fun updateAccount(
            localId: Long,
            name: String,
            emoji: String,
            balance: String,
            currency: String,
        ) = Unit
        override suspend fun deleteAccount(localId: Long) = Unit
    }

    private fun viewModel(
        accountLocalId: Long?,
        details: AccountDetails? = null,
        failOnLoad: Boolean = false,
    ) = AccountEditViewModel(
        accountLocalId = accountLocalId,
        accountsRepository = FakeAccountsRepository(details, failOnLoad),
    )

    @Test
    fun addMode_showsTheEmptyEditableForm() {
        val vm = viewModel(accountLocalId = null)
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                AccountEditScreen(accountLocalId = null, onDone = {}, viewModel = vm)
            }
        }

        // The editable form (Content state) is rendered — its name field is on screen.
        composeRule.onNodeWithText(context.getString(R.string.account_edit_name)).assertIsDisplayed()
    }

    @Test
    fun editMode_prefillsTheExistingAccount() {
        val account = AccountDetails(
            localId = 5,
            serverId = 50,
            name = "Основной счёт",
            emoji = "💳",
            balance = "1000",
            currency = "RUB",
        )
        val vm = viewModel(accountLocalId = 5, details = account)
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                AccountEditScreen(accountLocalId = 5, onDone = {}, viewModel = vm)
            }
        }

        composeRule.onNodeWithText("Основной счёт").assertIsDisplayed()
    }

    @Test
    fun loadFailure_showsTheErrorDialog() {
        val vm = viewModel(accountLocalId = 7, failOnLoad = true)
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                AccountEditScreen(accountLocalId = 7, onDone = {}, viewModel = vm)
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.error_retry)).assertIsDisplayed()
    }
}
