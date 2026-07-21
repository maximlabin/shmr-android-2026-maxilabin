package ru.labinmaxim.financeapp.feature.income.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.income.data.repository.IncomeRepository

class IncomeViewModel(
    private val repository: IncomeRepository = IncomeRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<IncomeUiState>(IncomeUiState.Loading)
    val uiState: StateFlow<IncomeUiState> = _uiState.asStateFlow()

    init {
        loadIncome()
    }

    fun retry() = loadIncome()

    private fun loadIncome() {
        viewModelScope.launch {
            _uiState.value = IncomeUiState.Loading
            _uiState.value = try {
                val data = repository.getIncomeForCurrentMonth()
                if (data.items.isEmpty()) {
                    IncomeUiState.Empty
                } else {
                    IncomeUiState.Content(items = data.items, totalText = data.totalText)
                }
            } catch (e: Exception) {
                IncomeUiState.Error(e.toErrorText())
            }
        }
    }
}
