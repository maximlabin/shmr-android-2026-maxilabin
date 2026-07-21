package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepository

class ExpensesViewModel(
    private val repository: ExpensesRepository = ExpensesRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExpensesUiState>(ExpensesUiState.Loading)
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    init {
        loadExpenses()
    }

    fun retry() = loadExpenses()

    private fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = ExpensesUiState.Loading
            _uiState.value = try {
                val data = repository.getExpensesForCurrentMonth()
                if (data.items.isEmpty()) {
                    ExpensesUiState.Empty
                } else {
                    ExpensesUiState.Content(items = data.items, totalText = data.totalText)
                }
            } catch (e: Exception) {
                ExpensesUiState.Error(e.toErrorText())
            }
        }
    }
}
