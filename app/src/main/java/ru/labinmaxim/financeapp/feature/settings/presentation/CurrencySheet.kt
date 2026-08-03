package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.labinmaxim.financeapp.R

private val SheetCornerRadius = 24.dp
private val SheetHorizontalPadding = 20.dp
private val TitleVerticalPadding = 12.dp
private val TitleFontSize = 28.sp
private val RowVerticalPadding = 16.dp
private val RowContentSpacing = 12.dp
private val FlagFontSize = 24.sp
private val CheckIconSize = 20.dp

/** Display currencies offered on the settings screen, matching the Figma frame. */
private data class CurrencyOption(
    val code: String,
    val flag: String,
    @StringRes val nameRes: Int,
)

private val Currencies = listOf(
    CurrencyOption("RUB", "🇷🇺", R.string.currency_rub),
    CurrencyOption("USD", "🇺🇸", R.string.currency_usd),
    CurrencyOption("EUR", "🇪🇺", R.string.currency_eur),
    CurrencyOption("GBP", "🇬🇧", R.string.currency_gbp),
    CurrencyOption("CNY", "🇨🇳", R.string.currency_cny),
)

/**
 * Bottom-sheet for choosing the app's display currency (Settings → Валюта):
 * a title over a divided list of currencies, each showing a flag, its localized
 * name and ISO code, with a check on the current choice. Picking one persists it
 * and closes the sheet.
 */
@Composable
fun CurrencySheet(
    onDismiss: () -> Unit,
    viewModel: CurrencyViewModel = hiltViewModel(),
) {
    val selected by viewModel.currency.collectAsStateWithLifecycle()
    CurrencySheetContent(
        selected = selected,
        onSelect = {
            viewModel.setCurrency(it)
            onDismiss()
        },
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySheetContent(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.settings_currency),
                fontSize = TitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    horizontal = SheetHorizontalPadding,
                    vertical = TitleVerticalPadding,
                ),
            )
            Currencies.forEach { option ->
                CurrencyRow(
                    option = option,
                    selected = option.code == selected,
                    onClick = { onSelect(option.code) },
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun CurrencyRow(
    option: CurrencyOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = SheetHorizontalPadding, vertical = RowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RowContentSpacing),
    ) {
        Text(text = option.flag, fontSize = FlagFontSize)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(option.nameRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = option.code,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = stringResource(R.string.picker_selected),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(CheckIconSize),
            )
        }
    }
}
