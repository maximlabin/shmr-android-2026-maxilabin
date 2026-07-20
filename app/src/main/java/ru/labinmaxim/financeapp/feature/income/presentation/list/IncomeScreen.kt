package ru.labinmaxim.financeapp.feature.income.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.IconListItem
import ru.labinmaxim.financeapp.core.designsystem.component.ItemsList
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar
import ru.labinmaxim.financeapp.feature.income.data.mock.IncomeMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun IncomeScreen(
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    viewModel: IncomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    IncomeScreenContent(uiState = uiState, onSettingsClick = onSettingsClick, onAnalyticsClick = onAnalyticsClick)
}

@Composable
private fun IncomeScreenContent(
    uiState: IncomeUiState,
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PeriodFilterBar(
            periodText = stringResource(R.string.mock_period),
            onSettingsClick = onSettingsClick,
            onAnalyticsClick = onAnalyticsClick,
        )
        when (uiState) {
            is IncomeUiState.Loading -> IncomeLoading()
            is IncomeUiState.Empty -> IncomeEmpty()
            is IncomeUiState.Error -> IncomeError(message = uiState.message)
            is IncomeUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = stringResource(R.string.income_total_label),
                totalText = uiState.totalText,
                key = { it.id },
            ) { income ->
                IconListItem(
                    emoji = income.emoji,
                    title = income.title,
                    trailText = income.trailText,
                )
            }
        }
    }
}

@Composable
private fun IncomeLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun IncomeEmpty() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.income_empty),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun IncomeError(message: String?) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message ?: stringResource(R.string.error_generic),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IncomeScreenContentPreview() {
    Shmrandroid2026maximlabinTheme {
        IncomeScreenContent(
            uiState = IncomeUiState.Content(
                items = IncomeMockData.items,
                totalText = "205 900 ₽",
            ),
            onSettingsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IncomeScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        IncomeScreenContent(uiState = IncomeUiState.Empty, onSettingsClick = {})
    }
}
