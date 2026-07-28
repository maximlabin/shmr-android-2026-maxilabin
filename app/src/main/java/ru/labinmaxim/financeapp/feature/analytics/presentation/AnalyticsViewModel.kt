package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.analytics.data.repository.AnalyticsRepository
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: AnalyticsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    private var selectedType = AnalyticsType.EXPENSES
    private var selectedPeriod = AnalyticsPeriod.MONTH
    private var customPeriodText = ""
    private var selectedCategoryIds = emptySet<String>()
    private var selectedAccountId = AnalyticsRepository.ALL_ID

    init {
        viewModelScope.launch {
            runCatching { repository.refresh() }
            loadAnalytics()
        }
    }

    fun retry() = loadAnalytics()

    fun onTypeSelected(type: AnalyticsType) {
        if (type == selectedType) return
        selectedType = type
        // Category ids belong to the previous type, so they no longer apply.
        selectedCategoryIds = emptySet()
        loadAnalytics()
    }

    fun onPeriodSelected(period: AnalyticsPeriod) {
        if (period == selectedPeriod) return
        selectedPeriod = period
        loadAnalytics()
    }

    fun onCustomPeriodSelected(text: String) {
        selectedPeriod = AnalyticsPeriod.CUSTOM
        customPeriodText = text
        loadAnalytics()
    }

    fun onCategoriesSelected(categoryIds: Set<String>) {
        if (categoryIds == selectedCategoryIds) return
        selectedCategoryIds = categoryIds
        loadAnalytics()
    }

    fun onAccountSelected(accountId: String) {
        if (accountId == selectedAccountId) return
        selectedAccountId = accountId
        loadAnalytics()
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.value = AnalyticsUiState.Loading
            try {
                val result = repository.load(
                    type = selectedType,
                    period = selectedPeriod,
                    customPeriodText = customPeriodText,
                    selectedAccountId = selectedAccountId,
                    selectedCategoryIds = selectedCategoryIds,
                )
                val filters = AnalyticsFilters(
                    type = selectedType,
                    period = selectedPeriod,
                    customPeriodText = customPeriodText,
                    categoryOptions = result.categoryOptions,
                    selectedCategoryIds = selectedCategoryIds,
                    accountOptions = result.accountOptions,
                    selectedAccountId = selectedAccountId,
                )
                _uiState.value = if (result.categories.isEmpty()) {
                    val suggestion = runCatching {
                        repository.findNearestPeriod(selectedType, selectedAccountId)
                    }.getOrNull()
                    AnalyticsUiState.Empty(filters = filters, suggestion = suggestion)
                } else {
                    AnalyticsUiState.Content(
                        totalText = result.totalText,
                        categories = result.categories,
                        transactions = result.transactions,
                        filters = filters,
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AnalyticsUiState.Error(e.toErrorText())
            }
        }
    }
}