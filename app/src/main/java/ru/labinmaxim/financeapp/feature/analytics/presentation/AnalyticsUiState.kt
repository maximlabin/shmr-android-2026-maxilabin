package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.runtime.Immutable
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsDateSuggestion
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction

sealed interface AnalyticsUiState {
    data object Loading : AnalyticsUiState

    @Immutable
    data class Empty(
        val filters: AnalyticsFilters,
        val suggestion: AnalyticsDateSuggestion? = null,
    ) : AnalyticsUiState
    data class Error(val message: UiText? = null) : AnalyticsUiState
    @Immutable
    data class Content(
        val totalText: String,
        val categories: List<AnalyticsCategory>,
        val filters: AnalyticsFilters,
        val transactions: List<AnalyticsTransaction>,
    ) : AnalyticsUiState
}
