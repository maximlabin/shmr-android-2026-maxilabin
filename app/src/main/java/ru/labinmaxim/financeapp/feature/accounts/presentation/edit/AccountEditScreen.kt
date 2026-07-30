package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AddAccountSheet
import ru.labinmaxim.financeapp.core.designsystem.component.ErrorDialog
import ru.labinmaxim.financeapp.core.util.currencySymbol
import ru.labinmaxim.financeapp.core.util.sanitizeEmojiInput

private val Currencies = listOf("RUB", "USD", "EUR")

private val CurrencySheetHorizontalPadding = 16.dp
private val CurrencySheetTitleFontSize = 28.sp
private val CurrencySheetTitleBottomPadding = 8.dp
private val CurrencySheetBottomSpacing = 16.dp
private val CurrencyRowMinHeight = 64.dp
private val CurrencyRowContentSpacing = 16.dp
private val CurrencyIconCircleSize = 40.dp
private val CurrencyCheckSize = 24.dp

/**
 * Add/edit an account through the same Figma bottom-sheet flow as the
 * transaction editor: [AddAccountSheet] drives balance/name/emoji/currency, and
 * tapping a row opens the matching input dialog (name/emoji) or the currency
 * selection sheet. The sheet persists via the offline-first repository, so the
 * accounts list refreshes on its own once [onDone] pops this destination.
 */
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

    when (val state = uiState) {
        is AccountEditUiState.Loading,
        is AccountEditUiState.Saving -> Unit

        is AccountEditUiState.Error -> ErrorDialog(onRetry = viewModel::retry, message = state.message)

        is AccountEditUiState.Content -> AccountEditSheet(
            content = state,
            onNameChange = viewModel::onNameChange,
            onEmojiChange = viewModel::onEmojiChange,
            onBalanceChange = viewModel::onBalanceChange,
            onCurrencySelected = viewModel::onCurrencySelected,
            onConfirm = viewModel::onSave,
            onDelete = viewModel::onDelete,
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
private fun AccountEditSheet(
    content: AccountEditUiState.Content,
    onNameChange: (String) -> Unit,
    onEmojiChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onConfirm: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showEmojiDialog by remember { mutableStateOf(false) }
    var showCurrencySheet by remember { mutableStateOf(false) }

    val notSet = stringResource(R.string.account_edit_not_set)

    AddAccountSheet(
        balance = content.balance,
        onBalanceChange = onBalanceChange,
        currencySymbol = currencySymbol(content.currency),
        nameText = content.name.ifBlank { notSet },
        emojiText = content.emoji.ifBlank { notSet },
        currencyText = "${content.currency} ${currencySymbol(content.currency)}",
        onConfirm = { if (content.canSave) onConfirm() },
        onDismiss = onDismiss,
        onNameClick = { showNameDialog = true },
        onEmojiClick = { showEmojiDialog = true },
        onCurrencyClick = { showCurrencySheet = true },
        showDelete = content.isEdit,
        onDelete = onDelete,
    )

    if (showNameDialog) {
        TextInputDialog(
            title = stringResource(R.string.account_edit_name),
            initialValue = content.name,
            onConfirm = {
                onNameChange(it)
                showNameDialog = false
            },
            onDismiss = { showNameDialog = false },
        )
    }

    if (showEmojiDialog) {
        TextInputDialog(
            title = stringResource(R.string.account_edit_emoji),
            initialValue = content.emoji,
            emojiOnly = true,
            onConfirm = {
                onEmojiChange(it)
                showEmojiDialog = false
            },
            onDismiss = { showEmojiDialog = false },
        )
    }

    if (showCurrencySheet) {
        CurrencySelectionSheet(
            selected = content.currency,
            onSelect = {
                onCurrencySelected(it)
                showCurrencySheet = false
            },
            onDismiss = { showCurrencySheet = false },
        )
    }
}

@Composable
private fun TextInputDialog(
    title: String,
    initialValue: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    emojiOnly: Boolean = false,
) {
    var text by rememberSaveable { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                // The icon field accepts a single emoji only; free text is rejected.
                onValueChange = { text = if (emojiOnly) sanitizeEmojiInput(it) else it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text(stringResource(R.string.picker_dialog_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.picker_dialog_cancel))
            }
        },
    )
}

/** Single-select currency sheet in the analytics filter style. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySelectionSheet(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = CurrencySheetBottomSpacing),
        ) {
            Text(
                text = stringResource(R.string.account_edit_currency),
                fontSize = CurrencySheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = CurrencySheetHorizontalPadding,
                    end = CurrencySheetHorizontalPadding,
                    bottom = CurrencySheetTitleBottomPadding,
                ),
            )
            Currencies.forEachIndexed { index, currency ->
                if (index > 0) {
                    HorizontalDivider()
                }
                CurrencyRow(
                    code = currency,
                    selected = currency == selected,
                    onClick = { onSelect(currency) },
                )
            }
        }
    }
}

@Composable
private fun CurrencyRow(
    code: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CurrencyRowMinHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = CurrencySheetHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CurrencyRowContentSpacing),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(CurrencyIconCircleSize),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = currencySymbol(code),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = code,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(CurrencyCheckSize),
            )
        }
    }
}
