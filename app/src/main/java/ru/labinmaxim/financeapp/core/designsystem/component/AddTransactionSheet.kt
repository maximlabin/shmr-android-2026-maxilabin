package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.Account
import ru.labinmaxim.financeapp.core.designsystem.icon.Card
import ru.labinmaxim.financeapp.core.designsystem.icon.Time
import ru.labinmaxim.financeapp.core.util.AmountEdit
import ru.labinmaxim.financeapp.core.util.amountBackspace
import ru.labinmaxim.financeapp.core.util.amountInsertDigit
import ru.labinmaxim.financeapp.core.util.amountInsertSeparator
import ru.labinmaxim.financeapp.ui.theme.ChartPurple
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SheetCornerRadius = 24.dp
private val SheetContentTopSpacing = 24.dp
private val AmountAreaHeight = 80.dp
private val AmountRowSpacing = 4.dp
// Extra width past the measured text so the caret at the end stays visible.
private val AmountCaretPadding = 10.dp
private val AmountUnderlineTopSpacing = 2.dp
private val AmountUnderlineWidth = 200.dp
private val AmountUnderlineHeight = 1.dp

private val FormTopSpacing = 16.dp
private val RowHorizontalPadding = 16.dp
private val RowVerticalPadding = 12.dp
private val RowContentSpacing = 16.dp
private val RowIconSize = 40.dp
private val RowIconGlyphSize = 16.dp
private val RowIconBorderWidth = 0.75.dp
private val ChipHorizontalPadding = 12.dp
private val ChipVerticalPadding = 6.dp

private val KeyboardTopSpacing = 45.dp

private val ConfirmFabSize = 56.dp
private val ConfirmFabCorner = 28.dp
private val ConfirmFabPadding = 16.dp
private val ConfirmIconSize = 24.dp

/**
 * Modal bottom sheet for adding a new expense / income, per the Figma
 * "add transaction" flow: a large amount with an underline, four form rows
 * (Статья / Дата / Время / Счёт) each carrying a leading icon and a trailing
 * value chip, a dark confirm FAB with a check, and the shared [NumericKeyboard]
 * driving the amount.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    amount: String,
    onAmountChange: (String) -> Unit,
    currencySymbol: String,
    categoryText: String,
    dateText: String,
    timeText: String,
    accountText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onCategoryClick: () -> Unit = {},
    onDateClick: () -> Unit = {},
    onTimeClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    showDelete: Boolean = false,
    onDelete: () -> Unit = {},
) {
    val amountField = rememberAmountField(amount)
    fun applyEdit(edit: AmountEdit) {
        amountField.value = TextFieldValue(edit.text, TextRange(edit.cursor))
        onAmountChange(edit.text)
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
                label = stringResource(R.string.add_transaction_category),
                valueText = categoryText,
                onClick = onCategoryClick,
            )
            HorizontalDivider()
            FormRow(
                icon = AppIcons.Time,
                label = stringResource(R.string.add_transaction_date),
                valueText = dateText,
                onClick = onDateClick,
            )
            HorizontalDivider()
            FormRow(
                icon = Icons.Outlined.Schedule,
                label = stringResource(R.string.add_transaction_time),
                valueText = timeText,
                onClick = onTimeClick,
            )
            HorizontalDivider()
            FormRow(
                icon = AppIcons.Card,
                label = stringResource(R.string.add_transaction_account),
                valueText = accountText,
                onClick = onAccountClick,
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
                            text = stringResource(R.string.transaction_edit_delete),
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
                        contentDescription = stringResource(R.string.add_transaction_confirm),
                        modifier = Modifier.size(ConfirmIconSize),
                    )
                }
            }
            Spacer(modifier = Modifier.height(KeyboardTopSpacing))
            NumericKeyboard(
                onDigitClick = { applyEdit(amountInsertDigit(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end, it)) },
                onDecimalClick = { applyEdit(amountInsertSeparator(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end)) },
                onDeleteClick = { applyEdit(amountBackspace(amountField.value.text, amountField.value.selection.start, amountField.value.selection.end)) },
            )
        }
    }
}

/**
 * Holds the amount as an editable [TextFieldValue] so the caret position survives across
 * keypad edits. Re-syncs from [amount] only when it diverges from our own text (e.g. the
 * screen loads or resets it), which keeps the caret put during normal typing.
 */
@Composable
internal fun rememberAmountField(amount: String): MutableState<TextFieldValue> {
    val state = remember { mutableStateOf(TextFieldValue(amount, TextRange(amount.length))) }
    if (amount != state.value.text) {
        state.value = TextFieldValue(amount, TextRange(amount.length))
    }
    return state
}

/**
 * The large amount line: an editable, read-only [BasicTextField] (the on-screen
 * [NumericKeyboard] drives input, so the system IME stays hidden) whose caret can be
 * tapped/dragged to edit mid-number, followed by the currency symbol. The field hugs its
 * text width via [rememberTextMeasurer] so the number+symbol pair stays centred.
 */
@Composable
internal fun AmountArea(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    currencySymbol: String,
) {
    val textStyle = MaterialTheme.typography.displayMedium.copy(
        color = MaterialTheme.colorScheme.onSurface,
    )
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fieldWidth = remember(value.text, textStyle) {
        val measured = measurer.measure(value.text.ifEmpty { "0" }, textStyle).size.width
        with(density) { measured.toDp() } + AmountCaretPadding
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(AmountAreaHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AmountRowSpacing),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                readOnly = true,
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = SolidColor(ChartPurple),
                modifier = Modifier.width(fieldWidth),
            )
            Text(
                text = currencySymbol,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(AmountUnderlineTopSpacing))
        Box(
            modifier = Modifier
                .width(AmountUnderlineWidth)
                .height(AmountUnderlineHeight)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

@Composable
internal fun FormRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RowContentSpacing),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(RowIconBorderWidth, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(RowIconSize),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(RowIconGlyphSize),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        ValueChip(text = valueText)
    }
}

@Composable
internal fun ValueChip(text: String) {
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(
                horizontal = ChipHorizontalPadding,
                vertical = ChipVerticalPadding,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AddTransactionSheetPreview() {
    Shmrandroid2026maximlabinTheme {
        AddTransactionSheet(
            amount = "214",
            onAmountChange = {},
            currencySymbol = "₽",
            categoryText = "Ремонт",
            dateText = "20 февраля",
            timeText = "23:42",
            accountText = "Сбер",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AddTransactionSheetDarkPreview() {
    Shmrandroid2026maximlabinTheme(darkTheme = true) {
        AddTransactionSheet(
            amount = "214",
            onAmountChange = {},
            currencySymbol = "₽",
            categoryText = "Ремонт",
            dateText = "20 февраля",
            timeText = "23:42",
            accountText = "Сбер",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
