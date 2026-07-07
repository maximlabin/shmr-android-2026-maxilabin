package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.feature.expenses.data.mock.ExpensesMockData

class ExpensesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ExpensesUiState>(ExpensesUiState.Loading)
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = ExpensesUiState.Loading
            val items = ExpensesMockData.items
            _uiState.value = if (items.isEmpty()) {
                ExpensesUiState.Empty
            } else {
                ExpensesUiState.Content(items = items, totalText = "-42 020 ₽")
            }
        }
    }
}
