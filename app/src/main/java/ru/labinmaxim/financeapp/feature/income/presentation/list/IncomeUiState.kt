package ru.labinmaxim.financeapp.feature.income.presentation.list

import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.feature.income.domain.model.Income

sealed interface IncomeUiState {
    data object Loading : IncomeUiState
    data object Empty : IncomeUiState
    data class Error(val message: UiText? = null) : IncomeUiState
    data class Content(val items: List<Income>, val totalText: String) : IncomeUiState
}
