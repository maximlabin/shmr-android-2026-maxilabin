package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val ListItemHeight = 72.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xxl,
    lineHeight = FontSize.xxl,
)

@Composable
fun IconListItem(
    emoji: String,
    title: String,
    trailText: String,
    modifier: Modifier = Modifier,
    trailSubtext: String = "",
) {
    Heading (
        modifier = modifier.height(ListItemHeight),
        lead = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(40.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text(
                        text = emoji,
                        style = EmojiTextStyle,
                    )
                }
            }
        },
        trail = {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = trailText,
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (trailSubtext.isNotBlank()) {
                    Text(
                        text = trailSubtext,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
