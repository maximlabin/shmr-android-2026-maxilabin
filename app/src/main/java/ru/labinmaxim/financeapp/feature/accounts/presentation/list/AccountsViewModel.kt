package ru.labinmaxim.financeapp.feature.accounts.presentation.list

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
import ru.labinmaxim.financeapp.core.util.isConnectivityError
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val repository: AccountsRepository,
) : ViewModel() {

    private val refreshError = MutableStateFlow<UiText?>(null)
    private val isRefreshing = MutableStateFlow(true)

    /** Today's date for the period pill — replaces the old hardcoded placeholder. */
    val periodText: String = LocalDate.now().format(DATE_FORMAT)

    val uiState: StateFlow<AccountsUiState> = combine(
        repository.observeAccounts(),
        refreshError,
        isRefreshing,
    ) { data, error, refreshing ->
        when {
            data.items.isNotEmpty() -> AccountsUiState.Content(items = data.items, totalText = data.totalText)
            refreshing -> AccountsUiState.Loading
            error != null -> AccountsUiState.Error(error)
            else -> AccountsUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AccountsUiState.Loading)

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
                // Offline is not an error: keep showing cached Room data (or Empty);
                // the global offline banner already signals the lack of connection.
                if (!e.isConnectivityError()) refreshError.value = e.toErrorText()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        private val DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM")
    }
}
