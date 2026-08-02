package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.core.util.isConnectivityError
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val repository: ExpensesRepository,
) : ViewModel() {

    private val refreshError = MutableStateFlow<UiText?>(null)
    private val isRefreshing = MutableStateFlow(true)
    private val period = MutableStateFlow(currentMonth())

    /** Selected filter range, used to seed the date-range picker. */
    val periodRange: StateFlow<Pair<LocalDate, LocalDate>> = period

    val periodText: StateFlow<String> = period
        .map { (start, end) -> "${start.format(PeriodFormat)} – ${end.format(PeriodFormat)}" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), formatPeriod(currentMonth()))

    val uiState: StateFlow<ExpensesUiState> = period.flatMapLatest { (start, end) ->
        combine(
            repository.observeExpenses(start.toString(), end.toString()),
            refreshError,
            isRefreshing,
        ) { data, error, refreshing ->
            when {
                data.items.isNotEmpty() -> ExpensesUiState.Content(items = data.items, totalText = data.totalText)
                refreshing -> ExpensesUiState.Loading
                error != null -> ExpensesUiState.Error(error)
                else -> ExpensesUiState.Empty
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ExpensesUiState.Loading)

    init {
        refresh()
    }

    fun retry() = refresh()

    fun onPeriodSelected(start: LocalDate, end: LocalDate) {
        period.value = start to end
        refresh()
    }

    private fun refresh() {
        val (start, end) = period.value
        viewModelScope.launch {
            isRefreshing.value = true
            refreshError.value = null
            try {
                repository.refresh(start.toString(), end.toString())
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
        private val PeriodFormat = DateTimeFormatter.ofPattern("d MMM")

        fun currentMonth(): Pair<LocalDate, LocalDate> {
            val today = LocalDate.now()
            return today.withDayOfMonth(1) to today
        }

        fun formatPeriod(range: Pair<LocalDate, LocalDate>): String =
            "${range.first.format(PeriodFormat)} – ${range.second.format(PeriodFormat)}"
    }
}
