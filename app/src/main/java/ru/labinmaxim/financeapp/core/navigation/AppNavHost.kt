package ru.labinmaxim.financeapp.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ru.labinmaxim.financeapp.feature.accounts.presentation.list.AccountsScreen
import ru.labinmaxim.financeapp.feature.expenses.presentation.list.ExpensesScreen
import ru.labinmaxim.financeapp.feature.income.presentation.list.IncomeScreen
import ru.labinmaxim.financeapp.feature.settings.presentation.SettingsScreen

private const val SETTINGS_ROUTE = "settings"

@Composable
fun AppNavHost(navController: NavHostController, contentPadding: PaddingValues) {
    val onSettingsClick = { navController.navigate(SETTINGS_ROUTE) }
    NavHost(
        navController = navController,
        startDestination = NavDestination.Expenses.route,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable(NavDestination.Expenses.route) { ExpensesScreen(onSettingsClick = onSettingsClick) }
        composable(NavDestination.Income.route) { IncomeScreen(onSettingsClick = onSettingsClick) }
        composable(NavDestination.Accounts.route) { AccountsScreen(onSettingsClick = onSettingsClick) }
        composable(SETTINGS_ROUTE) { SettingsScreen() }
    }
}
