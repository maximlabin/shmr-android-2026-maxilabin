package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.core.designsystem.component.Heading
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val TransactionRowHeight = 72.dp
private val TransactionIconCircleSize = 40.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xl,
    lineHeight = FontSize.xl,
)

@Composable
internal fun TransactionRow(transaction: AnalyticsTransaction) {
    Heading(
        modifier = Modifier.heightIn(min = TransactionRowHeight),
        lead = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(TransactionIconCircleSize),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text(
                        text = transaction.emoji,
                        style = EmojiTextStyle,
                    )
                }
            }
        },
        trail = {
            Text(
                text = transaction.trailText,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
    ) {
        Text(
            text = transaction.title,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = transaction.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
