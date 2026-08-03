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
    data object Analytics : AppScreen

    @Serializable
    data object Categories : AppScreen

    /** BDUI (DivKit) "About the app" screen. */
    @Serializable
    data object About : AppScreen

    /** Add (transactionLocalId == null) or edit a transaction of the given type. */
    @Serializable
    data class TransactionEdit(
        val isIncome: Boolean,
        val transactionLocalId: Long? = null,
    ) : AppScreen

    /** Add (accountLocalId == null) or edit an account. */
    @Serializable
    data class AccountEdit(
        val accountLocalId: Long? = null,
    ) : AppScreen
}
