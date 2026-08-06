package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.Account
import ru.labinmaxim.financeapp.core.designsystem.icon.Card
import ru.labinmaxim.financeapp.core.util.AmountEdit
import ru.labinmaxim.financeapp.core.util.amountBackspace
import ru.labinmaxim.financeapp.core.util.amountInsertDigit
import ru.labinmaxim.financeapp.core.util.amountInsertSeparator
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SheetCornerRadius = 24.dp
private val SheetContentTopSpacing = 24.dp
private val FormTopSpacing = 16.dp
private val KeyboardTopSpacing = 45.dp

private val ConfirmFabSize = 56.dp
private val ConfirmFabCorner = 28.dp
private val ConfirmFabPadding = 16.dp
private val ConfirmIconSize = 24.dp

/**
 * Add / edit an account through the same Figma flow as [AddTransactionSheet]:
 * the balance is the large amount driven by [NumericKeyboard], the remaining
 * fields (Название / Иконка / Валюта) are form rows with a trailing value chip,
 * and a dark confirm FAB commits. Text rows open input dialogs and the currency
 * row a selection sheet — the caller wires those via the `on*Click` callbacks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountSheet(
    balance: String,
    onBalanceChange: (String) -> Unit,
    currencySymbol: String,
    nameText: String,
    emojiText: String,
    currencyText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onNameClick: () -> Unit = {},
    onEmojiClick: () -> Unit = {},
    onCurrencyClick: () -> Unit = {},
    showDelete: Boolean = false,
    onDelete: () -> Unit = {},
) {
    val amountField = rememberAmountField(balance)
    fun applyEdit(edit: AmountEdit) {
        amountField.value = TextFieldValue(edit.text, TextRange(edit.cursor))
        onBalanceChange(edit.text)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(SheetContentTopSpacing))
            AmountArea(
                value = amountField.value,
                onValueChange = { amountField.value = it },
                currencySymbol = currencySymbol,
            )
            Spacer(modifier = Modifier.height(FormTopSpacing))
            FormRow(
                icon = AppIcons.Account,
                label = stringResource(R.string.account_edit_name),
                valueText = nameText,
                onClick = onNameClick,
            )
            HorizontalDivider()
            FormRow(
                icon = Icons.Outlined.EmojiEmotions,
                label = stringResource(R.string.account_edit_emoji),
                valueText = emojiText,
                onClick = onEmojiClick,
            )
            HorizontalDivider()
            FormRow(
                icon = AppIcons.Card,
                label = stringResource(R.string.account_edit_currency),
                valueText = currencyText,
                onClick = onCurrencyClick,
            )
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConfirmFabPadding),
                horizontalArrangement = if (showDelete) Arrangement.SpaceBetween else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showDelete) {
                    TextButton(onClick = onDelete) {
                        Text(
                            text = stringResource(R.string.account_edit_delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                FloatingActionButton(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(ConfirmFabCorner),
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.size(ConfirmFabSize),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.account_edit_save),
                        modifier = Modifier.size(ConfirmIconSize),
                    )
                }
            }
            Spacer(modifier = Modifier.height(KeyboardTopSpacing))
            NumericKeyboard(
                // Keys act at the caret so the balance can be edited mid-number, not just
                // appended; the helpers keep it money-shaped and never empty.
                onDigitClick = { applyEdit(amountInsertDigit(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end, it)) },
                onDecimalClick = { applyEdit(amountInsertSeparator(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end)) },
                onDeleteClick = { applyEdit(amountBackspace(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end)) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AddAccountSheetPreview() {
    Shmrandroid2026maximlabinTheme {
        AddAccountSheet(
            balance = "925000",
            onBalanceChange = {},
            currencySymbol = "₽",
            nameText = "Сбербанк",
            emojiText = "💳",
            currencyText = "RUB ₽",
            onConfirm = {},
            onDismiss = {},
            showDelete = true,
        )
    }
}
