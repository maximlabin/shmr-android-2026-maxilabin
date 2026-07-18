package ru.labinmaxim.financeapp.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ru.labinmaxim.financeapp.R

enum class NavDestination(val screen: AppScreen, @StringRes val labelRes: Int, @DrawableRes val iconRes: Int) {
    Expenses(screen = AppScreen.Expenses, labelRes = R.string.expenses_title, iconRes = R.drawable.ic_expenses),
    Income(screen = AppScreen.Income, labelRes = R.string.income_title, iconRes = R.drawable.ic_income),
    Accounts(screen = AppScreen.Accounts, labelRes = R.string.accounts_title, iconRes = R.drawable.ic_accounts),
}
