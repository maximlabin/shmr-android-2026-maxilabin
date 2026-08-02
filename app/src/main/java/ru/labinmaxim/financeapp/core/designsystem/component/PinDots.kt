package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val DotSize = 16.dp
private val DotSpacing = 16.dp
private val DotBorder = 1.dp

/**
 * Row of PIN progress dots: the first [filled] of [total] are solid, the rest are
 * hollow outlines. Matches the 112dp-wide indicator from the "Изменить ПИН-код"
 * Figma frame.
 */
@Composable
fun PinDots(
    filled: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(DotSpacing),
    ) {
        repeat(total) { index ->
            val dot = Modifier.size(DotSize).clip(CircleShape)
            Box(
                modifier = if (index < filled) {
                    dot.background(MaterialTheme.colorScheme.primary)
                } else {
                    dot.border(DotBorder, MaterialTheme.colorScheme.outline, CircleShape)
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PinDotsPreview() {
    Shmrandroid2026maximlabinTheme {
        PinDots(filled = 2, total = 4)
    }
}
