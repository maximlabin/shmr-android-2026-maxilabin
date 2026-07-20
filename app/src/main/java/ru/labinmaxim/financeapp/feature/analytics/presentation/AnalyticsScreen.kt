package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AppTopBar
import ru.labinmaxim.financeapp.core.designsystem.component.Heading
import ru.labinmaxim.financeapp.feature.analytics.data.mock.AnalyticsMockData
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction
import ru.labinmaxim.financeapp.ui.theme.ChartPink
import ru.labinmaxim.financeapp.ui.theme.ChartPurple
import ru.labinmaxim.financeapp.ui.theme.ChartTeal
import ru.labinmaxim.financeapp.ui.theme.FontSize
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val ChartColors = listOf(ChartPurple, ChartTeal, ChartPink)

private val DonutSize = 220.dp
private val DonutStrokeWidth = 20.dp
private val ChartSectionTopPadding = 32.dp
private val ChartSectionBottomPadding = 32.dp
private val LegendTopPadding = 24.dp
private val LegendItemSpacing = 16.dp
private val LegendDotSize = 12.dp
private val LegendDotSpacing = 8.dp

private val FilterRowHeight = 56.dp
private val FilterIconCircleSize = 32.dp
private val FilterIconSize = 18.dp
private val FilterRowVerticalPadding = 8.dp
private val FilterRowHorizontalPadding = 16.dp
private val FilterRowContentSpacing = 16.dp
private val ChipHorizontalPadding = 12.dp
private val ChipVerticalPadding = 4.dp
private val TransactionsTitlePadding = 16.dp
private val TransactionRowHeight = 72.dp
private val TransactionIconCircleSize = 40.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xl,
    lineHeight = FontSize.xl,
)

@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit,
    viewModel: AnalyticsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    AnalyticsScreenContent(uiState = uiState, onBackClick = onBackClick)
}

@Composable
private fun AnalyticsScreenContent(
    uiState: AnalyticsUiState,
    onBackClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.analytics_title),
            onBackClick = onBackClick,
        )
        when (uiState) {
            is AnalyticsUiState.Loading -> AnalyticsLoading()
            is AnalyticsUiState.Empty -> AnalyticsEmpty()
            is AnalyticsUiState.Content -> AnalyticsContent(uiState)
        }
    }
}

@Composable
private fun AnalyticsContent(content: AnalyticsUiState.Content) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            ChartSection(
                totalText = content.totalText,
                categories = content.categories,
            )
        }
        item {
            FilterRows(filters = content.filters)
        }
        item {
            Text(
                text = stringResource(R.string.analytics_transactions),
                fontSize = FontSize.xxl,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(TransactionsTitlePadding),
            )
        }
        items(content.transactions, key = { it.id }) { transaction ->
            TransactionRow(transaction = transaction)
            HorizontalDivider()
        }
    }
}

@Composable
private fun ChartSection(
    totalText: String,
    categories: List<AnalyticsCategory>,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = ChartSectionTopPadding, bottom = ChartSectionBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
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
        Row(
            modifier = Modifier.padding(top = LegendTopPadding),
            horizontalArrangement = Arrangement.spacedBy(LegendItemSpacing),
        ) {
            categories.forEachIndexed { index, category ->
                LegendItem(
                    name = category.name,
                    color = ChartColors[index % ChartColors.size],
                )
            }
        }
    }
}

@Composable
private fun DonutChart(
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
        categories.forEachIndexed { index, category ->
            val sweepAngle = if (total > 0) category.amount / total * 360f else 0f
            drawArc(
                color = ChartColors[index % ChartColors.size],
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
            modifier = Modifier.padding(start = LegendDotSpacing),
        )
    }
}

@Composable
private fun FilterRows(filters: AnalyticsFilters) {
    Column(
        modifier = Modifier
            .padding(vertical = FilterRowVerticalPadding)
            .fillMaxWidth()
    ) {
        FilterRow(
            icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
            label = stringResource(R.string.analytics_filter_type),
            value = filters.typeText,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.CalendarToday,
            label = stringResource(R.string.analytics_filter_period),
            value = filters.periodText,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.LocalOffer,
            label = stringResource(R.string.analytics_filter_categories),
            value = filters.categoriesText,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.CreditCard,
            label = stringResource(R.string.analytics_filter_account),
            value = filters.accountText,
        )
    }
}

@Composable
private fun FilterRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(FilterRowHeight)
            .padding(horizontal = FilterRowHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FilterRowContentSpacing),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(FilterIconCircleSize),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(FilterIconSize),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    horizontal = ChipHorizontalPadding,
                    vertical = ChipVerticalPadding,
                ),
            )
        }
    }
}

@Composable
private fun TransactionRow(transaction: AnalyticsTransaction) {
    Heading(
        modifier = Modifier.height(TransactionRowHeight),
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

@Composable
private fun AnalyticsLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AnalyticsEmpty() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.analytics_empty),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AnalyticsScreenPreview() {
    Shmrandroid2026maximlabinTheme {
        AnalyticsScreenContent(
            uiState = AnalyticsUiState.Content(
                totalText = "132 244 ₽",
                categories = AnalyticsMockData.categories,
                filters = AnalyticsMockData.filters,
                transactions = AnalyticsMockData.transactions,
            ),
            onBackClick = {},
        )
    }
}
