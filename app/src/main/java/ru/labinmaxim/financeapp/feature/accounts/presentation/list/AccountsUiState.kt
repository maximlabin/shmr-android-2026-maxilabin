package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account

sealed interface AccountsUiState {
    data object Loading : AccountsUiState
    data object Empty : AccountsUiState
    data class Error(val message: UiText? = null) : AccountsUiState
    data class Content(val items: List<Account>, val totalText: String) : AccountsUiState
}
