package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AppTopBar
import ru.labinmaxim.financeapp.core.designsystem.component.DateRangeBottomSheet
import ru.labinmaxim.financeapp.core.designsystem.component.ErrorDialog
import ru.labinmaxim.financeapp.feature.analytics.data.mock.AnalyticsMockData
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType
import ru.labinmaxim.financeapp.ui.theme.FontSize
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme
import java.time.format.DateTimeFormatter

// Matches AnalyticsCalculator.parseCustomPeriod's expected "dd.MM.yyyy – dd.MM.yyyy".
private val CustomPeriodFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private val TransactionsBlockTopSpacing = 24.dp
private val TransactionsTitleHorizontalPadding = 16.dp
private val TransactionsTitleVerticalPadding = 8.dp
private val EmptyHorizontalPadding = 24.dp
private val EmptyContentSpacing = 16.dp

@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AnalyticsScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onTypeSelected = viewModel::onTypeSelected,
        onPeriodSelected = viewModel::onPeriodSelected,
        onCustomPeriodSelected = viewModel::onCustomPeriodSelected,
        onCategoriesSelected = viewModel::onCategoriesSelected,
        onAccountSelected = viewModel::onAccountSelected,
        onRetry = viewModel::retry,
    )
}

@Composable
private fun AnalyticsScreenContent(
    uiState: AnalyticsUiState,
    onBackClick: () -> Unit,
    onTypeSelected: (AnalyticsType) -> Unit,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onCustomPeriodSelected: (String) -> Unit,
    onCategoriesSelected: (Set<String>) -> Unit,
    onAccountSelected: (String) -> Unit,
    onRetry: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.analytics_title),
            onBackClick = onBackClick,
        )
        when (uiState) {
            is AnalyticsUiState.Loading -> AnalyticsLoading()
            is AnalyticsUiState.Empty -> AnalyticsEmpty(
                empty = uiState,
                onTypeSelected = onTypeSelected,
                onPeriodSelected = onPeriodSelected,
                onCustomPeriodSelected = onCustomPeriodSelected,
                onCategoriesSelected = onCategoriesSelected,
                onAccountSelected = onAccountSelected,
            )
            is AnalyticsUiState.Error -> ErrorDialog(onRetry = onRetry, message = uiState.message)
            is AnalyticsUiState.Content -> AnalyticsContent(
                content = uiState,
                onTypeSelected = onTypeSelected,
                onPeriodSelected = onPeriodSelected,
                onCustomPeriodSelected = onCustomPeriodSelected,
                onCategoriesSelected = onCategoriesSelected,
                onAccountSelected = onAccountSelected,
            )
        }
    }
}

@Composable
private fun AnalyticsContent(
    content: AnalyticsUiState.Content,
    onTypeSelected: (AnalyticsType) -> Unit,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onCustomPeriodSelected: (String) -> Unit,
    onCategoriesSelected: (Set<String>) -> Unit,
    onAccountSelected: (String) -> Unit,
) {
    var showChartDetailSheet by rememberSaveable { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            ChartSection(
                totalText = content.totalText,
                categories = content.categories,
                onChartClick = { showChartDetailSheet = true },
            )
        }
        item {
            AnalyticsFilterPanel(
                filters = content.filters,
                onTypeSelected = onTypeSelected,
                onPeriodSelected = onPeriodSelected,
                onCustomPeriodSelected = onCustomPeriodSelected,
                onCategoriesSelected = onCategoriesSelected,
                onAccountSelected = onAccountSelected,
            )
        }
        item {
            Spacer(modifier = Modifier.height(TransactionsBlockTopSpacing))
        }
        item {
            Text(
                text = stringResource(R.string.analytics_transactions),
                fontSize = FontSize.xxl,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = TransactionsTitleHorizontalPadding, vertical = TransactionsTitleVerticalPadding),
            )
        }
        items(content.transactions, key = { it.id }) { transaction ->
            TransactionRow(transaction = transaction)
            HorizontalDivider()
        }
    }

    if (showChartDetailSheet) {
        ChartDetailBottomSheet(
            totalText = content.totalText,
            categories = content.categories,
            onDismiss = { showChartDetailSheet = false },
        )
    }
}

/**
 * Filter rows plus their bottom sheets. Shared by [AnalyticsContent] and
 * [AnalyticsEmpty] so the filter panel stays reachable even when the current
 * filters yield no results (e.g. a category with no transactions). Sheet
 * visibility is local UI state and lives here, not in the ViewModel.
 */
@Composable
private fun AnalyticsFilterPanel(
    filters: AnalyticsFilters,
    onTypeSelected: (AnalyticsType) -> Unit,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onCustomPeriodSelected: (String) -> Unit,
    onCategoriesSelected: (Set<String>) -> Unit,
    onAccountSelected: (String) -> Unit,
) {
    var showTypeSheet by rememberSaveable { mutableStateOf(false) }
    var showPeriodSheet by rememberSaveable { mutableStateOf(false) }
    var showCategoriesSheet by rememberSaveable { mutableStateOf(false) }
    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    var showCustomPeriodSheet by rememberSaveable { mutableStateOf(false) }

    FilterRows(
        filters = filters,
        onTypeClick = { showTypeSheet = true },
        onPeriodClick = { showPeriodSheet = true },
        onCategoriesClick = { showCategoriesSheet = true },
        onAccountClick = { showAccountSheet = true },
    )

    if (showTypeSheet) {
        TypeFilterBottomSheet(
            selectedType = filters.type,
            onApply = { type ->
                onTypeSelected(type)
                showTypeSheet = false
            },
            onDismiss = { showTypeSheet = false },
        )
    }

    if (showPeriodSheet) {
        PeriodFilterBottomSheet(
            selectedPeriod = filters.period,
            customPeriodText = filters.customPeriodText,
            onSelect = { period ->
                showPeriodSheet = false
                if (period == AnalyticsPeriod.CUSTOM) {
                    showCustomPeriodSheet = true
                } else {
                    onPeriodSelected(period)
                }
            },
            onDismiss = { showPeriodSheet = false },
        )
    }

    if (showCustomPeriodSheet) {
        DateRangeBottomSheet(
            onApply = { start, end ->
                onCustomPeriodSelected("${start.format(CustomPeriodFormat)} – ${end.format(CustomPeriodFormat)}")
                showCustomPeriodSheet = false
            },
            onDismiss = { showCustomPeriodSheet = false },
        )
    }

    if (showCategoriesSheet) {
        CategoriesFilterBottomSheet(
            options = filters.categoryOptions,
            selectedIds = filters.selectedCategoryIds,
            onApply = { ids ->
                onCategoriesSelected(ids)
                showCategoriesSheet = false
            },
            onDismiss = { showCategoriesSheet = false },
        )
    }

    if (showAccountSheet) {
        AccountFilterBottomSheet(
            options = filters.accountOptions,
            selectedAccountId = filters.selectedAccountId,
            onSelect = { accountId ->
                onAccountSelected(accountId)
                showAccountSheet = false
            },
            onDismiss = { showAccountSheet = false },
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
private fun AnalyticsEmpty(
    empty: AnalyticsUiState.Empty,
    onTypeSelected: (AnalyticsType) -> Unit,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onCustomPeriodSelected: (String) -> Unit,
    onCategoriesSelected: (Set<String>) -> Unit,
    onAccountSelected: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AnalyticsFilterPanel(
            filters = empty.filters,
            onTypeSelected = onTypeSelected,
            onPeriodSelected = onPeriodSelected,
            onCustomPeriodSelected = onCustomPeriodSelected,
            onCategoriesSelected = onCategoriesSelected,
            onAccountSelected = onAccountSelected,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = EmptyHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EmptyContentSpacing, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(R.string.analytics_empty),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            if (empty.suggestion != null) {
                Text(
                    text = stringResource(R.string.analytics_empty_suggestion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = { onCustomPeriodSelected(empty.suggestion.periodText) }) {
                    Text(text = empty.suggestion.label)
                }
            }
        }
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
            onTypeSelected = {},
            onPeriodSelected = {},
            onCustomPeriodSelected = {},
            onCategoriesSelected = {},
            onAccountSelected = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AnalyticsEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        AnalyticsScreenContent(
            uiState = AnalyticsUiState.Empty(filters = AnalyticsMockData.filters),
            onBackClick = {},
            onTypeSelected = {},
            onPeriodSelected = {},
            onCustomPeriodSelected = {},
            onCategoriesSelected = {},
            onAccountSelected = {},
        )
    }
}
