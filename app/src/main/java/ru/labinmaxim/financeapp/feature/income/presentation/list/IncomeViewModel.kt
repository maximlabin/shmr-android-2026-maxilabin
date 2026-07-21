package ru.labinmaxim.financeapp.feature.income.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.feature.income.data.mock.IncomeMockData

class IncomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<IncomeUiState>(IncomeUiState.Loading)
    val uiState: StateFlow<IncomeUiState> = _uiState.asStateFlow()

    init {
        loadIncome()
    }

    private fun loadIncome() {
        viewModelScope.launch {
            _uiState.value = IncomeUiState.Loading
            val items = IncomeMockData.items
            _uiState.value = if (items.isEmpty()) {
                IncomeUiState.Empty
            } else {
                IncomeUiState.Content(items = items, totalText = "205 900 ₽")
            }
        }
    }
}
