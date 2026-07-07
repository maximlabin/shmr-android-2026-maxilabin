package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Base building block for homogeneous rows across screens (expenses, income, accounts).
 * Every row is composed of the same three slots so screens only differ in what they put inside.
 */
@Composable
fun ListItem(
    modifier: Modifier = Modifier,
    lead: (@Composable () -> Unit)? = null,
    trail: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        lead?.invoke()
        Column(modifier = Modifier.weight(1f), content = content)
        trail?.invoke()
    }
}

@Preview(showBackground = true)
@Composable
private fun ListItemPreview() {
    MaterialTheme {
        ListItem(
            lead = { Box(modifier = Modifier.width(40.dp)) },
            trail = { Box(modifier = Modifier.width(60.dp)) },
        ) {
            Text("Заголовок", style = MaterialTheme.typography.bodyLarge)
            Text("Подзаголовок", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
