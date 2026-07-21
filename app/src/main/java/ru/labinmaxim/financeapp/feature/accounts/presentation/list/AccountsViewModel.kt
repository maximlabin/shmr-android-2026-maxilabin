package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository

class AccountsViewModel(
    private val repository: AccountsRepository = AccountsRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<AccountsUiState>(AccountsUiState.Loading)
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    init {
        loadAccounts()
    }

    fun retry() = loadAccounts()

    private fun loadAccounts() {
        viewModelScope.launch {
            _uiState.value = AccountsUiState.Loading
            _uiState.value = try {
                val data = repository.getAccounts()
                if (data.items.isEmpty()) {
                    AccountsUiState.Empty
                } else {
                    AccountsUiState.Content(items = data.items, totalText = data.totalText)
                }
            } catch (e: Exception) {
                AccountsUiState.Error(e.toErrorText())
            }
        }
    }
}
