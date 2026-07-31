package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.currencySymbol
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SymbolBadgeSize = 40.dp

/** Currency codes offered by default, matching the API's supported currencies. */
val DefaultCurrencies: List<String> = listOf("RUB", "USD", "EUR")

/**
 * Single-choice currency picker built on [PickerBottomSheet] / [SelectableListItem].
 * Stateless: the caller supplies the available [currencies] (defaults to
 * [DefaultCurrencies]), the currently [selected] code and receives the pick via
 * [onSelect]. Each row shows the currency symbol badge and its localized name.
 */
@Composable
fun CurrencyPicker(
    selected: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    currencies: List<String> = DefaultCurrencies,
) {
    PickerBottomSheet(
        title = stringResource(R.string.picker_currency_title),
        items = currencies,
        key = { it },
        onDismiss = onDismiss,
        modifier = modifier,
    ) { code ->
        SelectableListItem(
            title = currencyDisplayName(code),
            supportingText = code,
            selected = code == selected,
            onClick = { onSelect(code) },
            lead = { SymbolBadge(code) },
        )
    }
}

@Composable
private fun SymbolBadge(code: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.size(SymbolBadgeSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = currencySymbol(code),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun currencyDisplayName(code: String): String = when (code) {
    "RUB" -> stringResource(R.string.currency_rub)
    "USD" -> stringResource(R.string.currency_usd)
    "EUR" -> stringResource(R.string.currency_eur)
    else -> code
}

@Preview(showBackground = true, widthDp = 412, heightDp = 400)
@Composable
private fun CurrencyPickerPreview() {
    Shmrandroid2026maximlabinTheme {
        CurrencyPicker(
            selected = "RUB",
            onSelect = {},
            onDismiss = {},
        )
    }
}
