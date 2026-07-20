package ru.labinmaxim.financeapp.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppScreen : NavKey {

    @Serializable
    data object Expenses : AppScreen

    @Serializable
    data object Income : AppScreen

    @Serializable
    data object Accounts : AppScreen

    @Serializable
    data object Settings : AppScreen

    @Serializable
    data object Analytics : AppScreen
}
