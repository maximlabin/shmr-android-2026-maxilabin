package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.feature.accounts.data.mock.AccountsMockData

class AccountsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AccountsUiState>(AccountsUiState.Loading)
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    init {
        loadAccounts()
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            _uiState.value = AccountsUiState.Loading
            val items = AccountsMockData.items
            _uiState.value = if (items.isEmpty()) {
                AccountsUiState.Empty
            } else {
                AccountsUiState.Content(items = items, totalText = "925 000 ₽")
            }
        }
    }
}
