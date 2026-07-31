package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Shared list template for expenses, income and accounts screens:
 * a total header followed by homogeneous rows.
 */
@Composable
fun <T> ItemsList(
    items: List<T>,
    totalLabel: String,
    totalText: String,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    Column(modifier = modifier) {
        Column(modifier = Modifier
            .height(117.dp)
            .padding(start = 20.dp, end = 20.dp, top=12.dp, bottom=32.dp)) {
            Text(
                text = totalLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            )
            Text(
                text = totalText,

                style = MaterialTheme.typography.displayMedium,
            )
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items, key = key) { item ->
                itemContent(item)
            }
        }
    }
}
