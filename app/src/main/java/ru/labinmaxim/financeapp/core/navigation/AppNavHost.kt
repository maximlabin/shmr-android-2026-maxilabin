package ru.labinmaxim.financeapp.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import ru.labinmaxim.financeapp.feature.accounts.presentation.edit.AccountEditScreen
import ru.labinmaxim.financeapp.feature.accounts.presentation.list.AccountsScreen
import ru.labinmaxim.financeapp.feature.about.presentation.AboutScreen
import ru.labinmaxim.financeapp.feature.analytics.presentation.AnalyticsScreen
import ru.labinmaxim.financeapp.feature.categories.presentation.CategoriesScreen
import ru.labinmaxim.financeapp.feature.expenses.presentation.list.ExpensesScreen
import ru.labinmaxim.financeapp.feature.income.presentation.list.IncomeScreen
import ru.labinmaxim.financeapp.feature.transactions.presentation.edit.TransactionEditScreen

@Composable
fun AppNavHost(
    backStack: NavBackStack<NavKey>,
    contentPadding: PaddingValues,
    onSettingsClick: () -> Unit,
) {
    val onAnalyticsClick: () -> Unit = { backStack.add(AppScreen.Analytics) }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = Modifier.padding(contentPadding),
        sceneStrategies = listOf(DialogSceneStrategy()),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AppScreen.Expenses> {
                ExpensesScreen(
                    onSettingsClick = onSettingsClick,
                    onAnalyticsClick = onAnalyticsClick,
                    onItemClick = { localId ->
                        backStack.add(AppScreen.TransactionEdit(isIncome = false, transactionLocalId = localId))
                    },
                )
            }
            entry<AppScreen.Income> {
                IncomeScreen(
                    onSettingsClick = onSettingsClick,
                    onAnalyticsClick = onAnalyticsClick,
                    onItemClick = { localId ->
                        backStack.add(AppScreen.TransactionEdit(isIncome = true, transactionLocalId = localId))
                    },
                )
            }
            entry<AppScreen.Accounts> {
                AccountsScreen(
                    onSettingsClick = onSettingsClick,
                    onAnalyticsClick = onAnalyticsClick,
                    onItemClick = { localId ->
                        backStack.add(AppScreen.AccountEdit(accountLocalId = localId))
                    },
                )
            }
            entry<AppScreen.Analytics> { AnalyticsScreen(onBackClick = { backStack.removeLastOrNull() }) }
            entry<AppScreen.Categories> { CategoriesScreen(onBackClick = { backStack.removeLastOrNull() }) }
            entry<AppScreen.About> {
                AboutScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                        // Re-open the Settings sheet the user came from, so BDUI
                        // "back" returns to Settings rather than the bare tab.
                        onSettingsClick()
                    },
                )
            }
            entry<AppScreen.TransactionEdit>(metadata = DialogSceneStrategy.dialog()) { key ->
                TransactionEditScreen(
                    isIncome = key.isIncome,
                    transactionLocalId = key.transactionLocalId,
                    onDone = { backStack.removeLastOrNull() },
                )
            }
            entry<AppScreen.AccountEdit>(metadata = DialogSceneStrategy.dialog()) { key ->
                AccountEditScreen(
                    accountLocalId = key.accountLocalId,
                    onDone = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
