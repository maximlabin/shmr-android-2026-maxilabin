package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepository
import javax.inject.Inject

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val repository: ExpensesRepository,
) : ViewModel() {

    private val refreshError = MutableStateFlow<UiText?>(null)
    private val isRefreshing = MutableStateFlow(true)

    val uiState: StateFlow<ExpensesUiState> = combine(
        repository.observeExpenses(),
        refreshError,
        isRefreshing,
    ) { data, error, refreshing ->
        when {
            data.items.isNotEmpty() -> ExpensesUiState.Content(items = data.items, totalText = data.totalText)
            refreshing -> ExpensesUiState.Loading
            error != null -> ExpensesUiState.Error(error)
            else -> ExpensesUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ExpensesUiState.Loading)

    init {
        refresh()
    }

    fun retry() = refresh()

    private fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            refreshError.value = null
            try {
                repository.refresh()
            } catch (e: Exception) {
                refreshError.value = e.toErrorText()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
