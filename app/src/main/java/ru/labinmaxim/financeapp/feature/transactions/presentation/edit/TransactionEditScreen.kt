package ru.labinmaxim.financeapp.feature.transactions.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AddTransactionSheet
import ru.labinmaxim.financeapp.core.designsystem.component.ErrorDialog
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.util.formatMoney
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val DialogRowSpacing = 12.dp

private val DateFormatter = DateTimeFormatter.ofPattern("d MMMM")
private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Add/edit a transaction through the Figma bottom-sheet flow. Both entry points
 * (FAB and tapping a list row) route here; the sheet is driven by
 * [TransactionEditViewModel] and persists via the offline-first repository, so
 * the observing lists refresh on their own once [onDone] pops this destination.
 */
@Composable
fun TransactionEditScreen(
    isIncome: Boolean,
    transactionLocalId: Long?,
    onDone: () -> Unit,
    viewModel: TransactionEditViewModel = hiltViewModel(
        creationCallback = { factory: TransactionEditViewModel.Factory ->
            factory.create(isIncome, transactionLocalId)
        },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NavigateOnDone(viewModel.done, onDone)

    when (val state = uiState) {
        is TransactionEditUiState.Loading,
        is TransactionEditUiState.Saving -> Unit

        is TransactionEditUiState.Error -> ErrorDialog(onRetry = viewModel::retry, message = state.message)

        is TransactionEditUiState.Content -> TransactionEditSheet(
            content = state,
            onAmountChange = viewModel::onAmountChange,
            onDateChange = viewModel::onDateChange,
            onTimeChange = viewModel::onTimeChange,
            onCategorySelected = viewModel::onCategorySelected,
            onAccountSelected = viewModel::onAccountSelected,
            onConfirm = viewModel::onSave,
            onDismiss = onDone,
        )
    }
}

@Composable
private fun NavigateOnDone(done: Flow<Unit>, onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        done.collect { onDone() }
    }
}

@Composable
private fun TransactionEditSheet(
    content: TransactionEditUiState.Content,
    onAmountChange: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onAccountSelected: (AccountDetails) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }

    val notSelected = stringResource(R.string.transaction_edit_not_selected)

    AddTransactionSheet(
        amount = content.amount,
        onAmountChange = onAmountChange,
        categoryText = content.selectedCategory?.let { "${it.emoji} ${it.name}" } ?: notSelected,
        dateText = content.date.format(DateFormatter),
        timeText = content.time.format(TimeFormatter),
        accountText = content.selectedAccount?.name ?: notSelected,
        onConfirm = { if (content.canSave) onConfirm() },
        onDismiss = onDismiss,
        onCategoryClick = { showCategoryDialog = true },
        onDateClick = { showDateDialog = true },
        onTimeClick = { showTimeDialog = true },
        onAccountClick = { showAccountDialog = true },
    )

    if (showCategoryDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.transaction_edit_category),
            options = content.categories,
            selected = content.selectedCategory,
            optionLabel = { "${it.emoji} ${it.name}" },
            onSelect = {
                onCategorySelected(it)
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false },
        )
    }

    if (showAccountDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.transaction_edit_account),
            options = content.accounts,
            selected = content.selectedAccount,
            optionLabel = { "${it.name} · ${formatMoney(it.balance, it.currency)}" },
            onSelect = {
                onAccountSelected(it)
                showAccountDialog = false
            },
            onDismiss = { showAccountDialog = false },
        )
    }

    if (showDateDialog) {
        DatePickerModal(
            initialDate = content.date,
            onConfirm = {
                onDateChange(it)
                showDateDialog = false
            },
            onDismiss = { showDateDialog = false },
        )
    }

    if (showTimeDialog) {
        TimePickerModal(
            initialTime = content.time,
            onConfirm = {
                onTimeChange(it)
                showTimeDialog = false
            },
            onDismiss = { showTimeDialog = false },
        )
    }
}

@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = option == selected,
                                onClick = { onSelect(option) },
                            )
                            .padding(vertical = DialogRowSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DialogRowSpacing),
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                        )
                        Text(text = optionLabel(option))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.picker_dialog_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    val date = if (millis != null) {
                        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    } else {
                        initialDate
                    }
                    onConfirm(date)
                },
            ) {
                Text(stringResource(R.string.picker_dialog_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.picker_dialog_cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerModal(
    initialTime: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.picker_dialog_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.picker_dialog_cancel))
            }
        },
        text = {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                TimePicker(state = state)
            }
        },
    )
}
