package ru.labinmaxim.financeapp.feature.transactions.presentation.edit

import androidx.compose.runtime.Immutable
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.util.UiText
import java.time.LocalDate
import java.time.LocalTime

/**
 * State of the shared add/edit transaction screen. [Content] carries the whole
 * editable form plus the picker options resolved from Room; [Saving] blocks the
 * form while the optimistic write happens.
 */
sealed interface TransactionEditUiState {
    data object Loading : TransactionEditUiState
    data object Saving : TransactionEditUiState
    data class Error(val message: UiText? = null) : TransactionEditUiState

    @Immutable
    data class Content(
        val isEdit: Boolean,
        val amount: String,
        val comment: String,
        val date: LocalDate,
        val time: LocalTime,
        val selectedCategory: Category?,
        val selectedAccount: AccountDetails?,
        val categories: List<Category>,
        val accounts: List<AccountDetails>,
    ) : TransactionEditUiState {
        val canSave: Boolean
            get() = amount.isNotBlank() &&
                amount.toBigDecimalOrNull() != null &&
                selectedCategory != null &&
                selectedAccount != null
    }
}
