package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory

private val DonutSize = 220.dp
private val DonutStrokeWidth = 20.dp
private val ChartSectionTopPadding = 32.dp
private val ChartSectionBottomPadding = 32.dp
private val LegendTopPadding = 24.dp
private val LegendHorizontalPadding = 16.dp
private val LegendItemSpacing = 16.dp
private val LegendRowSpacing = 8.dp
private val LegendDotSize = 12.dp
private val LegendDotSpacing = 8.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChartSection(
    totalText: String,
    categories: List<AnalyticsCategory>,
    onChartClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = ChartSectionTopPadding, bottom = ChartSectionBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.clickable(onClick = onChartClick),
        ) {
            DonutChart(
                categories = categories,
                modifier = Modifier.size(DonutSize),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.analytics_total_for_period),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = LegendHorizontalPadding,
                    top = LegendTopPadding,
                    end = LegendHorizontalPadding,
                ),
            horizontalArrangement = Arrangement.spacedBy(LegendItemSpacing, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(LegendRowSpacing),
        ) {
            categories.forEach { category ->
                LegendItem(
                    name = category.name,
                    color = Color(category.color),
                )
            }
        }
    }
}

@Composable
internal fun DonutChart(
    categories: List<AnalyticsCategory>,
    modifier: Modifier = Modifier,
) {
    val total = categories.sumOf { it.amount }.toFloat()
    Canvas(modifier = modifier) {
        val strokeWidth = DonutStrokeWidth.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(
            x = (size.width - diameter) / 2,
            y = (size.height - diameter) / 2,
        )
        var startAngle = -90f
        categories.forEach { category ->
            val sweepAngle = if (total > 0) category.amount / total * 360f else 0f
            drawArc(
                color = Color(category.color),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth),
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
private fun LegendItem(name: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(LegendDotSize)
                .background(color = color, shape = CircleShape),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(start = LegendDotSpacing),
        )
    }
}
