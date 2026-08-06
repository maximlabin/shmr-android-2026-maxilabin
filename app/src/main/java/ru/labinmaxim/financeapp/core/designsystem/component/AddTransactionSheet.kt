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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.Account
import ru.labinmaxim.financeapp.core.designsystem.icon.Card
import ru.labinmaxim.financeapp.core.designsystem.icon.Time
import ru.labinmaxim.financeapp.core.util.appendAmountDigit
import ru.labinmaxim.financeapp.core.util.appendAmountSeparator
import ru.labinmaxim.financeapp.ui.theme.ChartPurple
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SheetCornerRadius = 24.dp
private val SheetContentTopSpacing = 24.dp
private val AmountAreaHeight = 80.dp
private val AmountRowSpacing = 4.dp
private val AmountCursorWidth = 2.dp
private val AmountCursorHeight = 48.dp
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
                amount = amount,
                currencySymbol = stringResource(R.string.add_transaction_currency),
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
                onDigitClick = { onAmountChange(appendAmountDigit(amount, it)) },
                onDecimalClick = { onAmountChange(appendAmountSeparator(amount)) },
                onDeleteClick = { onAmountChange(amount.dropLast(1)) },
            )
        }
    }
}

@Composable
internal fun AmountArea(amount: String, currencySymbol: String) {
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
            Text(
                text = amount.ifEmpty { "0" },
                style = MaterialTheme.typography.displayMedium,
                color = if (amount.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = currencySymbol,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
                modifier = Modifier
                    .width(AmountCursorWidth)
                    .height(AmountCursorHeight)
                    .background(ChartPurple),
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
            categoryText = "Ремонт",
            dateText = "20 февраля",
            timeText = "23:42",
            accountText = "Сбер",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
