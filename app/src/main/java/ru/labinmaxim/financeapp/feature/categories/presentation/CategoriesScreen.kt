package ru.labinmaxim.financeapp.feature.categories.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.AppTopBar
import ru.labinmaxim.financeapp.core.designsystem.component.InlineError
import ru.labinmaxim.financeapp.core.designsystem.component.SearchTextField
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SearchHorizontalPadding = 16.dp
private val SearchVerticalPadding = 8.dp
private val RowHeight = 56.dp
private val RowHorizontalPadding = 16.dp
private val RowContentSpacing = 12.dp
private val EmojiFontSize = 24.sp

@Composable
fun CategoriesScreen(
    onBackClick: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::retry,
    )
}

@Composable
private fun CategoriesScreenContent(
    uiState: CategoriesUiState,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.categories_title),
            onBackClick = onBackClick,
        )
        val query = (uiState as? CategoriesUiState.Content)?.query.orEmpty()
        SearchTextField(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = stringResource(R.string.categories_search_hint),
            modifier = Modifier.padding(
                horizontal = SearchHorizontalPadding,
                vertical = SearchVerticalPadding,
            ),
        )
        when (uiState) {
            is CategoriesUiState.Loading -> CategoriesLoading()
            is CategoriesUiState.Error -> InlineError(onRetry = onRetry, message = uiState.message)
            is CategoriesUiState.Content ->
                if (uiState.items.isEmpty()) {
                    CategoriesEmpty()
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.items, key = { it.id }) { category ->
                            CategoryRow(category)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
        }
    }
}

@Composable
private fun CategoryRow(category: CategoryUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .padding(horizontal = RowHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RowContentSpacing),
    ) {
        Text(text = category.emoji, fontSize = EmojiFontSize)
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CategoriesLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun CategoriesEmpty() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.categories_nothing_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun CategoriesScreenPreview() {
    Shmrandroid2026maximlabinTheme {
        CategoriesScreenContent(
            uiState = CategoriesUiState.Content(
                query = "",
                items = listOf(
                    CategoryUi(1, "🏠", "Аренда квартиры"),
                    CategoryUi(2, "👕", "Одежда"),
                    CategoryUi(3, "🐾", "На собачку"),
                    CategoryUi(4, "🛠️", "Ремонт квартиры"),
                    CategoryUi(5, "🛒", "Продукты"),
                ),
            ),
            onBackClick = {},
        )
    }
}
