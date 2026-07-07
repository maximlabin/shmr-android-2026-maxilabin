package ru.labinmaxim.financeapp.feature.expenses.presentation.list

import android.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.core.designsystem.component.ListItem
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar
import ru.labinmaxim.financeapp.core.designsystem.icon.expensesIconFor
import ru.labinmaxim.financeapp.feature.expenses.data.mock.ExpensesMockData
import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses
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
            is ExpensesUiState.Content -> ExpensesList(
                items = uiState.items,
                totalText = uiState.totalText,
            )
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

@Composable
private fun ExpensesList(
    items: List<Expenses>,
    totalText: String,
) {
    LazyColumn {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(text = "расходы, всего", style = MaterialTheme.typography.bodyMedium, color = Color(0xCC49454F))
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            HorizontalDivider()
        }
        items(items, key = { it.id }) { expense ->
            ExpensesRow(expense)
            HorizontalDivider()
        }
    }
}

@Composable
private fun ExpensesRow(expense: Expenses) {
    ListItem(
        lead = {
            Icon(
                imageVector = expensesIconFor(expense.iconTag),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        },
        trail = {
            Text(
                text = expense.trailText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
        },
    ) {
        Text(text = expense.title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = expense.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                totalText = "-42 020 ₽",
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
