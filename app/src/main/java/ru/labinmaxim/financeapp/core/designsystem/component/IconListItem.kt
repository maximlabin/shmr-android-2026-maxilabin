package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val ListItemTextStyle = TextStyle(
    fontSize = FontSize.lg,
    lineHeight = FontSize.lg,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)

private val ListItemNumbersStyle = TextStyle(
    fontSize = FontSize.md,
    lineHeight = FontSize.md,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.sp,
)

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.lg,
    lineHeight = FontSize.lg,
)

@Composable
fun IconListItem(
    emoji: String,
    title: String,
    trailText: String,
    modifier: Modifier = Modifier,
) {
    Heading (
        modifier = modifier,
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
            Text(
                text = trailText,
                style = ListItemTextStyle,
            )
        },
    ) {
        Text(
            text = title,
            style = ListItemNumbersStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
