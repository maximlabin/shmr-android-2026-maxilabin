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
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.core.designsystem.component.IconListItem
import ru.labinmaxim.financeapp.core.designsystem.component.ItemsList
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar
import ru.labinmaxim.financeapp.feature.income.data.mock.IncomeMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun IncomeScreen(viewModel: IncomeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    IncomeScreenContent(uiState = uiState)
}

@Composable
private fun IncomeScreenContent(uiState: IncomeUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        PeriodFilterBar(periodText = "12 июня")
        when (uiState) {
            is IncomeUiState.Loading -> IncomeLoading()
            is IncomeUiState.Empty -> IncomeEmpty()
            is IncomeUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = "доходы, всего",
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
            text = "Доходов пока нет",
            style = MaterialTheme.typography.bodyLarge,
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
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IncomeScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        IncomeScreenContent(uiState = IncomeUiState.Empty)
    }
}
