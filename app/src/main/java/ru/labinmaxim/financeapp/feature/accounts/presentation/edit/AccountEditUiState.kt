package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import androidx.compose.runtime.Immutable
import ru.labinmaxim.financeapp.core.util.UiText

/**
 * State of the shared add/edit account screen. [Content] carries the editable
 * form; [Saving] blocks it while the optimistic write runs.
 */
sealed interface AccountEditUiState {
    data object Loading : AccountEditUiState
    data object Saving : AccountEditUiState
    data class Error(val message: UiText? = null) : AccountEditUiState

    @Immutable
    data class Content(
        val isEdit: Boolean,
        val name: String,
        val emoji: String,
        val balance: String,
        val currency: String,
    ) : AccountEditUiState {
        val canSave: Boolean
            get() = name.isNotBlank() &&
                balance.toBigDecimalOrNull() != null &&
                currency.isNotBlank()
    }
}
