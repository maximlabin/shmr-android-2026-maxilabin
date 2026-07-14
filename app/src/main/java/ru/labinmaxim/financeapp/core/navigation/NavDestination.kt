package ru.labinmaxim.financeapp.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.ui.graphics.vector.ImageVector
import ru.labinmaxim.financeapp.R

enum class NavDestination(val screen: AppScreen, @StringRes val labelRes: Int, val icon: ImageVector) {
    Expenses(screen = AppScreen.Expenses, labelRes = R.string.expenses_title, icon = Icons.Outlined.Receipt),
    Income(screen = AppScreen.Income, labelRes = R.string.income_title, icon = Icons.AutoMirrored.Outlined.TrendingUp),
    Accounts(screen = AppScreen.Accounts, labelRes = R.string.accounts_title, icon = Icons.Outlined.Person),
}
