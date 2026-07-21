package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType

private val FilterRowHeight = 56.dp
private val FilterIconCircleSize = 32.dp
private val FilterIconSize = 18.dp
private val FilterRowVerticalPadding = 8.dp
private val FilterRowHorizontalPadding = 16.dp
private val FilterRowContentSpacing = 16.dp
private val ChipHorizontalPadding = 12.dp
private val ChipVerticalPadding = 4.dp

internal fun AnalyticsType.labelRes(): Int = when (this) {
    AnalyticsType.EXPENSES -> R.string.analytics_type_expenses
    AnalyticsType.INCOME -> R.string.analytics_type_income
    AnalyticsType.ALL -> R.string.analytics_type_all
}

internal fun AnalyticsPeriod.labelRes(): Int = when (this) {
    AnalyticsPeriod.CUSTOM -> R.string.analytics_period_custom
    AnalyticsPeriod.WEEK -> R.string.analytics_period_week
    AnalyticsPeriod.MONTH -> R.string.analytics_period_month
    AnalyticsPeriod.QUARTER -> R.string.analytics_period_quarter
    AnalyticsPeriod.YEAR -> R.string.analytics_period_year
}

@Composable
internal fun FilterRows(
    filters: AnalyticsFilters,
    onTypeClick: () -> Unit,
    onPeriodClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAccountClick: () -> Unit,
) {
    val selectedCategoriesText = filters.categoryOptions
        .filter { it.id in filters.selectedCategoryIds }
        .joinToString { it.name }
        .ifEmpty { stringResource(R.string.analytics_categories_all) }
    val selectedAccountText = filters.accountOptions
        .firstOrNull { it.id == filters.selectedAccountId }
        ?.name
        .orEmpty()
    Column(
        modifier = Modifier
            .padding(vertical = FilterRowVerticalPadding)
            .fillMaxWidth()
    ) {
        FilterRow(
            icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
            label = stringResource(R.string.analytics_filter_type),
            value = stringResource(filters.type.labelRes()),
            onClick = onTypeClick,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.CalendarToday,
            label = stringResource(R.string.analytics_filter_period),
            value = if (filters.period == AnalyticsPeriod.CUSTOM) {
                filters.customPeriodText
            } else {
                stringResource(filters.period.labelRes())
            },
            onClick = onPeriodClick,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.LocalOffer,
            label = stringResource(R.string.analytics_filter_categories),
            value = selectedCategoriesText,
            onClick = onCategoriesClick,
        )
        HorizontalDivider()
        FilterRow(
            icon = Icons.Outlined.CreditCard,
            label = stringResource(R.string.analytics_filter_account),
            value = selectedAccountText,
            onClick = onAccountClick,
        )
    }
}

@Composable
private fun FilterRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(FilterRowHeight)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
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
