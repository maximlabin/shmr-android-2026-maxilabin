package ru.labinmaxim.financeapp.feature.accounts.presentation.list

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
import ru.labinmaxim.financeapp.feature.accounts.data.mock.AccountsMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun AccountsScreen(viewModel: AccountsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    AccountsScreenContent(uiState = uiState)
}

@Composable
private fun AccountsScreenContent(uiState: AccountsUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        PeriodFilterBar(periodText = "12 июня")
        when (uiState) {
            is AccountsUiState.Loading -> AccountsLoading()
            is AccountsUiState.Empty -> AccountsEmpty()
            is AccountsUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = "баланс, всего",
                totalText = uiState.totalText,
                key = { it.id },
            ) { account ->
                IconListItem(
                    emoji = account.emoji,
                    title = account.title,
                    trailText = account.trailText,
                )
            }
        }
    }
}

@Composable
private fun AccountsLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AccountsEmpty() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Счетов пока нет",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountsScreenContentPreview() {
    Shmrandroid2026maximlabinTheme {
        AccountsScreenContent(
            uiState = AccountsUiState.Content(
                items = AccountsMockData.items,
                totalText = "925 000 ₽",
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountsScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        AccountsScreenContent(uiState = AccountsUiState.Empty)
    }
}
