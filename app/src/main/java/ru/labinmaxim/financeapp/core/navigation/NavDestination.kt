package ru.labinmaxim.financeapp.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.ui.graphics.vector.ImageVector

enum class NavDestination(val route: String, val label: String, val icon: ImageVector) {
    Expenses(route = "expenses", label = "Расходы", icon = Icons.Outlined.Receipt),
    Income(route = "income", label = "Доходы", icon = Icons.AutoMirrored.Outlined.TrendingUp),
    Accounts(route = "accounts", label = "Счета", icon = Icons.Outlined.Person),
}
