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
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.core.designsystem.component.IconListItem
import ru.labinmaxim.financeapp.core.designsystem.component.ItemsList
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar
import ru.labinmaxim.financeapp.feature.expenses.data.mock.ExpensesMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun ExpensesScreen(viewModel: ExpensesViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    ExpensesScreenContent(uiState = uiState)
}

@Composable
private fun ExpensesScreenContent(uiState: ExpensesUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        PeriodFilterBar(periodText = "12 июня")
        when (uiState) {
            is ExpensesUiState.Loading -> ExpensesLoading()
            is ExpensesUiState.Empty -> ExpensesEmpty()
            is ExpensesUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = "расходы, всего",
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
            text = "Расходов пока нет",
            style = MaterialTheme.typography.bodyLarge,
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
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpensesScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        ExpensesScreenContent(uiState = ExpensesUiState.Empty)
    }
}
