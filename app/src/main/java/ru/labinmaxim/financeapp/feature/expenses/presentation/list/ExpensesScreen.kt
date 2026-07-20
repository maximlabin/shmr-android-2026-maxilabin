package ru.labinmaxim.financeapp.feature.expenses.presentation.list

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
import ru.labinmaxim.financeapp.feature.expenses.data.mock.ExpensesMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun ExpensesScreen(
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    viewModel: ExpensesViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    ExpensesScreenContent(uiState = uiState, onSettingsClick = onSettingsClick, onAnalyticsClick = onAnalyticsClick)
}

@Composable
private fun ExpensesScreenContent(
    uiState: ExpensesUiState,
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
            is ExpensesUiState.Loading -> ExpensesLoading()
            is ExpensesUiState.Empty -> ExpensesEmpty()
            is ExpensesUiState.Error -> ExpensesError(message = uiState.message)
            is ExpensesUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = stringResource(R.string.expenses_total_label),
                totalText = uiState.totalText,
                key = { it.id },
            ) { expense ->
                IconListItem(
                    emoji = expense.emoji,
                    title = expense.title,
                    trailText = expense.trailText,
                )
            }
        }
    }
}

@Composable
private fun ExpensesLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ExpensesEmpty() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.expenses_empty),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun ExpensesError(message: String?) {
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
private fun ExpensesScreenContentPreview() {
    Shmrandroid2026maximlabinTheme {
        ExpensesScreenContent(
            uiState = ExpensesUiState.Content(
                items = ExpensesMockData.items,
                totalText = "42 020 ₽",
            ),
            onSettingsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpensesScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        ExpensesScreenContent(uiState = ExpensesUiState.Empty, onSettingsClick = {})
    }
}
