package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import androidx.compose.runtime.Immutable
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses

sealed interface ExpensesUiState {
    data object Loading : ExpensesUiState
    data object Empty : ExpensesUiState
    data class Error(val message: UiText? = null) : ExpensesUiState

    @Immutable
    data class Content(val items: List<Expenses>, val totalText: String) : ExpensesUiState
}
