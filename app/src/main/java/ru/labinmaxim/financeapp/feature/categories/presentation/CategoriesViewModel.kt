package ru.labinmaxim.financeapp.feature.categories.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.data.repository.CategoriesRepository
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.util.toErrorText
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repository: CategoriesRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    private val _uiState = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        refresh()
        observeCategories()
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun retry() {
        _uiState.value = CategoriesUiState.Loading
        refresh()
        observeCategories()
    }

    private fun refresh() {
        viewModelScope.launch { runCatching { repository.refresh() } }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            combine(repository.observeAllCategories(), query) { categories, q ->
                CategoriesUiState.Content(query = q, items = filter(categories, q))
            }
                .catch { _uiState.value = CategoriesUiState.Error(it.toErrorText()) }
                .collect { _uiState.value = it }
        }
    }

    private fun filter(categories: List<Category>, query: String): List<CategoryUi> {
        val trimmed = query.trim()
        return categories
            .filter { trimmed.isEmpty() || it.name.contains(trimmed, ignoreCase = true) }
            .map { CategoryUi(id = it.id, emoji = it.emoji, name = it.name) }
    }
}
