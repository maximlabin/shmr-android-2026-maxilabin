package ru.labinmaxim.financeapp.feature.analytics.presentation

import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction

sealed interface AnalyticsUiState {
    data object Loading : AnalyticsUiState
    data object Empty : AnalyticsUiState
    data class Content(
        val totalText: String,
        val categories: List<AnalyticsCategory>,
        val filters: AnalyticsFilters,
        val transactions: List<AnalyticsTransaction>,
    ) : AnalyticsUiState
}
