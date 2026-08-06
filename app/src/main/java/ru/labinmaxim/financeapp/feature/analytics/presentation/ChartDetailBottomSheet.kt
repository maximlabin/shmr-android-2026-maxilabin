package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import kotlin.math.roundToInt
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory

private val DetailSheetHorizontalPadding = 16.dp
private val DetailSheetTitleFontSize = 24.sp
private val DetailSheetTitleBottomPadding = 16.dp
private val DetailDonutSize = 220.dp
private val DetailDonutBottomPadding = 32.dp
private val DetailRowSpacing = 20.dp
private val DetailDotSize = 12.dp
private val DetailDotSpacing = 8.dp
private val DetailProgressTopPadding = 8.dp
private val DetailProgressHeight = 6.dp
private val DetailSheetBottomSpacing = 24.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChartDetailBottomSheet(
    totalText: String,
    categories: List<AnalyticsCategory>,
    onDismiss: () -> Unit,
) {
    val total = categories.sumOf { it.amount }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = DetailSheetBottomSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.analytics_chart_detail),
                fontSize = DetailSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = DetailSheetTitleBottomPadding),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(bottom = DetailDonutBottomPadding),
            ) {
                DonutChart(
                    categories = categories,
                    modifier = Modifier.size(DetailDonutSize),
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
            categories.forEachIndexed { index, category ->
                DetailCategoryRow(
                    category = category,
                    color = Color(category.color),
                    fraction = if (total > 0) category.amount.toFloat() / total else 0f,
                    modifier = Modifier.padding(
                        start = DetailSheetHorizontalPadding,
                        end = DetailSheetHorizontalPadding,
                        bottom = if (index == categories.lastIndex) 0.dp else DetailRowSpacing,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DetailCategoryRow(
    category: AnalyticsCategory,
    color: Color,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(DetailDotSize)
                    .background(color = color, shape = CircleShape),
            )
            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(start = DetailDotSpacing)
                    .weight(1f),
            )
            Text(
                text = formatMoney(BigDecimal(category.amount), "RUB"),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = " (${(fraction * 100).roundToInt()}%)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .padding(top = DetailProgressTopPadding)
                .fillMaxWidth()
                .height(DetailProgressHeight)
                .background(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color = color, shape = CircleShape),
            )
        }
    }
}
