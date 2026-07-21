package ru.labinmaxim.financeapp.feature.income.domain.model

data class Income(
    val id: String,
    val title: String,
    val subtitle: String,
    val createdAt: String,
    val trailTag: String,
    val trailText: String,
    val emoji: String,
)
