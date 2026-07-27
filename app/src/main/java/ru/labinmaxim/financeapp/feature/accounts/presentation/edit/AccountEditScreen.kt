package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AppTopBar
import ru.labinmaxim.financeapp.core.designsystem.component.ErrorDialog
import ru.labinmaxim.financeapp.core.util.currencySymbol
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val FieldSpacing = 16.dp
private val ScreenPadding = 16.dp
private val ButtonSpacing = 12.dp
private val FieldVerticalPadding = 16.dp

private val Currencies = listOf("RUB", "USD", "EUR")

@Composable
fun AccountEditScreen(
    accountLocalId: Long?,
    onDone: () -> Unit,
    viewModel: AccountEditViewModel = hiltViewModel(
        creationCallback = { factory: AccountEditViewModel.Factory ->
            factory.create(accountLocalId)
        },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NavigateOnDone(viewModel.done, onDone)
    AccountEditScreenContent(
        uiState = uiState,
        onBackClick = onDone,
        onNameChange = viewModel::onNameChange,
        onEmojiChange = viewModel::onEmojiChange,
        onBalanceChange = viewModel::onBalanceChange,
        onCurrencySelected = viewModel::onCurrencySelected,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
        onRetry = viewModel::retry,
    )
}

@Composable
private fun NavigateOnDone(done: Flow<Unit>, onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        done.collect { onDone() }
    }
}

@Composable
private fun AccountEditScreenContent(
    uiState: AccountEditUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmojiChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit = {},
) {
    val isEdit = (uiState as? AccountEditUiState.Content)?.isEdit == true
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(
                if (isEdit) R.string.account_edit_edit_title else R.string.account_edit_add_title,
            ),
            onBackClick = onBackClick,
        )
        when (uiState) {
            is AccountEditUiState.Loading,
            is AccountEditUiState.Saving -> LoadingBox()

            is AccountEditUiState.Error -> ErrorDialog(onRetry = onRetry, message = uiState.message)

            is AccountEditUiState.Content -> AccountForm(
                content = uiState,
                onNameChange = onNameChange,
                onEmojiChange = onEmojiChange,
                onBalanceChange = onBalanceChange,
                onCurrencySelected = onCurrencySelected,
                onSave = onSave,
                onDelete = onDelete,
            )
        }
    }
}

@Composable
private fun AccountForm(
    content: AccountEditUiState.Content,
    onNameChange: (String) -> Unit,
    onEmojiChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FieldSpacing),
    ) {
        OutlinedTextField(
            value = content.name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.account_edit_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = content.emoji,
            onValueChange = onEmojiChange,
            label = { Text(stringResource(R.string.account_edit_emoji)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = content.balance,
            onValueChange = onBalanceChange,
            label = { Text(stringResource(R.string.account_edit_balance)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        PickerField(
            label = stringResource(R.string.account_edit_currency),
            value = "${content.currency} ${currencySymbol(content.currency)}",
            onClick = { showCurrencyDialog = true },
        )
        Spacer(modifier = Modifier.height(ButtonSpacing))
        Button(
            onClick = onSave,
            enabled = content.canSave,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.account_edit_save))
        }
        if (content.isEdit) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.account_edit_delete),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }

    if (showCurrencyDialog) {
        CurrencyDialog(
            selected = content.currency,
            onSelect = {
                onCurrencySelected(it)
                showCurrencyDialog = false
            },
            onDismiss = { showCurrencyDialog = false },
        )
    }
}

@Composable
private fun PickerField(label: String, value: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = FieldVerticalPadding),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        HorizontalDivider(modifier = Modifier.padding(top = FieldVerticalPadding))
    }
}

@Composable
private fun CurrencyDialog(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.account_edit_currency)) },
        text = {
            Column {
                Currencies.forEach { currency ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = currency == selected,
                                onClick = { onSelect(currency) },
                            )
                            .padding(vertical = ButtonSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = currency == selected,
                            onClick = { onSelect(currency) },
                        )
                        Text(text = "$currency ${currencySymbol(currency)}")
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

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AccountEditScreenPreview() {
    Shmrandroid2026maximlabinTheme {
        AccountEditScreenContent(
            uiState = AccountEditUiState.Content(
                isEdit = true,
                name = "Сбербанк",
                emoji = "💳",
                balance = "925000",
                currency = "RUB",
            ),
            onBackClick = {},
            onNameChange = {},
            onEmojiChange = {},
            onBalanceChange = {},
            onCurrencySelected = {},
            onSave = {},
            onDelete = {},
        )
    }
}
