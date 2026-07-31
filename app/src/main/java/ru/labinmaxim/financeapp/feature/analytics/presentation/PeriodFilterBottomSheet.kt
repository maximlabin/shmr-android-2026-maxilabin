package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod

private val PeriodSheetHorizontalPadding = 16.dp
private val PeriodSheetTitleFontSize = 28.sp
private val PeriodSheetTitleBottomPadding = 8.dp
private val PeriodOptionRowMinHeight = 56.dp
private val PeriodOptionRowVerticalPadding = 8.dp
private val PeriodOptionCheckSize = 24.dp
private val PeriodSheetBottomSpacing = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PeriodFilterBottomSheet(
    selectedPeriod: AnalyticsPeriod,
    customPeriodText: String,
    onSelect: (AnalyticsPeriod) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = PeriodSheetBottomSpacing),
        ) {
            Text(
                text = stringResource(R.string.analytics_filter_period),
                fontSize = PeriodSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = PeriodSheetHorizontalPadding,
                    end = PeriodSheetHorizontalPadding,
                    bottom = PeriodSheetTitleBottomPadding,
                ),
            )
            AnalyticsPeriod.entries.forEachIndexed { index, period ->
                if (index > 0) {
                    HorizontalDivider()
                }
                PeriodOptionRow(
                    label = stringResource(period.labelRes()),
                    subtitle = customPeriodText.takeIf { period == AnalyticsPeriod.CUSTOM },
                    selected = period == selectedPeriod,
                    onClick = { onSelect(period) },
                )
            }
        }
    }
}

@Composable
private fun PeriodOptionRow(
    label: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PeriodOptionRowMinHeight)
            .clickable(onClick = onClick)
            .padding(
                horizontal = PeriodSheetHorizontalPadding,
                vertical = PeriodOptionRowVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(PeriodOptionCheckSize),
            )
        }
    }
}
