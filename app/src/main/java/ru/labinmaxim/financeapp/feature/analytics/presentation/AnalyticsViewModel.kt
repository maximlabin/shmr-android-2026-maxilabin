package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.feature.analytics.data.mock.AnalyticsMockData

class AnalyticsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.value = AnalyticsUiState.Loading
            val categories = AnalyticsMockData.categories
            _uiState.value = if (categories.isEmpty()) {
                AnalyticsUiState.Empty
            } else {
                AnalyticsUiState.Content(
                    totalText = "132 244 ₽",
                    categories = categories,
                    filters = AnalyticsMockData.filters,
                    transactions = AnalyticsMockData.transactions,
                )
            }
        }
    }
}
