package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.BarChart
import ru.labinmaxim.financeapp.ui.theme.FontSize
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val PeriodFilterBarIconSize = 20.dp

@Composable
fun PeriodFilterBar(
    periodText: String,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAnalyticsClick: () -> Unit = {},
    onPeriodClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clickable(onClick = onPeriodClick),
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(PeriodFilterBarIconSize),
                )
                Text(
                    text = periodText,
                    fontSize = FontSize.md,
                    lineHeight = FontSize.xl,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = AppIcons.BarChart,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onAnalyticsClick)
                    .padding(12.dp),
            )
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onSettingsClick)
                    .padding(12.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 108)
@Composable
private fun PeriodFilterBarPreview() {
    Shmrandroid2026maximlabinTheme {
        Column {
            Spacer(modifier = Modifier.height(44.dp))
            PeriodFilterBar(
                periodText = "12 Июня",
                onSettingsClick = {},
            )
        }
    }
}


