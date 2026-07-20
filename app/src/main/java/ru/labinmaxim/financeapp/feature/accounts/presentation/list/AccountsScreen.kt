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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.IconListItem
import ru.labinmaxim.financeapp.core.designsystem.component.ItemsList
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar
import ru.labinmaxim.financeapp.feature.accounts.data.mock.AccountsMockData
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

@Composable
fun AccountsScreen(
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    viewModel: AccountsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    AccountsScreenContent(uiState = uiState, onSettingsClick = onSettingsClick, onAnalyticsClick = onAnalyticsClick)
}

@Composable
private fun AccountsScreenContent(
    uiState: AccountsUiState,
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit = {},
) {
    Column(modifier = Modifier
        .fillMaxSize()
    ) {
        PeriodFilterBar(
            periodText = stringResource(R.string.mock_period),
            onSettingsClick = onSettingsClick,
            onAnalyticsClick = onAnalyticsClick,
        )
        when (uiState) {
            is AccountsUiState.Loading -> AccountsLoading()
            is AccountsUiState.Empty -> AccountsEmpty()
            is AccountsUiState.Error -> AccountsError(message = uiState.message)
            is AccountsUiState.Content -> ItemsList(
                items = uiState.items,
                totalLabel = stringResource(R.string.accounts_total_label),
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
            text = stringResource(R.string.accounts_empty),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun AccountsError(message: String?) {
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
private fun AccountsScreenContentPreview() {
    Shmrandroid2026maximlabinTheme {
        AccountsScreenContent(
            uiState = AccountsUiState.Content(
                items = AccountsMockData.items,
                totalText = "925 000 ₽",
            ),
            onSettingsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountsScreenEmptyPreview() {
    Shmrandroid2026maximlabinTheme {
        AccountsScreenContent(uiState = AccountsUiState.Empty, onSettingsClick = {})
    }
}
