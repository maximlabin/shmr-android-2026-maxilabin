package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account

sealed interface AccountsUiState {
    data object Loading : AccountsUiState
    data object Empty : AccountsUiState
    data class Error(val message: String? = null) : AccountsUiState
    data class Content(val items: List<Account>, val totalText: String) : AccountsUiState
}
