package ru.labinmaxim.financeapp.feature.categories.presentation

import ru.labinmaxim.financeapp.core.util.UiText

/** A single "статья" (category) row: leading emoji and its name. */
data class CategoryUi(
    val id: Int,
    val emoji: String,
    val name: String,
)

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState

    /**
     * Loaded categories. [items] is already filtered by [query]; an empty list
     * with a non-blank [query] means "nothing found".
     */
    data class Content(
        val query: String,
        val items: List<CategoryUi>,
    ) : CategoriesUiState

    data class Error(val message: UiText? = null) : CategoriesUiState
}
