package ru.labinmaxim.financeapp.core.domain.model

/** A transaction category (reference data), for pickers on add/edit screens. */
data class Category(
    val id: Int,
    val name: String,
    val emoji: String,
    val isIncome: Boolean,
)
