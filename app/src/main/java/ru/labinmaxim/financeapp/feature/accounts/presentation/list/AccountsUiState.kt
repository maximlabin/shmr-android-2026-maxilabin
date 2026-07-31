package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import androidx.compose.runtime.Immutable
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account

sealed interface AccountsUiState {
    data object Loading : AccountsUiState
    data object Empty : AccountsUiState
    data class Error(val message: UiText? = null) : AccountsUiState

    @Immutable
    data class Content(val items: List<Account>, val totalText: String) : AccountsUiState
}
