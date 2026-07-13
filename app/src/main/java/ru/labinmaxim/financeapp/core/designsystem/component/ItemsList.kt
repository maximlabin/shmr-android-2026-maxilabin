package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val TotalSumTextStyle = TextStyle(
    fontSize = FontSize.display,
    lineHeight = FontSize.display,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.sp,
)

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
    LazyColumn(modifier = modifier) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )
                Text(
                    text = totalText,
                    style = TotalSumTextStyle,
                )
            }
        }
        items(items, key = key) { item ->
            itemContent(item)
        }
    }
}
