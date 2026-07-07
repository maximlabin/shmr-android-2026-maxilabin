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

@Composable
fun AppNavHost(navController: NavHostController, contentPadding: PaddingValues) {
    NavHost(
        navController = navController,
        startDestination = NavDestination.Expenses.route,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable(NavDestination.Expenses.route) { ExpensesScreen() }
        composable(NavDestination.Income.route) { IncomeScreen() }
        composable(NavDestination.Accounts.route) { AccountsScreen() }
    }
}
