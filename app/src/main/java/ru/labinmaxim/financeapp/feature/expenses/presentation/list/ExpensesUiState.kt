package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses

sealed interface ExpensesUiState {
    data object Loading : ExpensesUiState
    data object Empty : ExpensesUiState
    data class Error(val message: String? = null) : ExpensesUiState
    data class Content(val items: List<Expenses>, val totalText: String) : ExpensesUiState
}
