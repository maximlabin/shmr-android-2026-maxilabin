package ru.labinmaxim.financeapp.core.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.Accounts
import ru.labinmaxim.financeapp.core.designsystem.icon.Expenses
import ru.labinmaxim.financeapp.core.designsystem.icon.Income

enum class NavDestination(val screen: AppScreen, @StringRes val labelRes: Int, val icon: ImageVector) {
    Expenses(screen = AppScreen.Expenses, labelRes = R.string.expenses_title, icon = AppIcons.Expenses),
    Income(screen = AppScreen.Income, labelRes = R.string.income_title, icon = AppIcons.Income),
    Accounts(screen = AppScreen.Accounts, labelRes = R.string.accounts_title, icon = AppIcons.Accounts),
}
