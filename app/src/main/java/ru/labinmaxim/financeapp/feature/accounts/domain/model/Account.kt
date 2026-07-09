package ru.labinmaxim.financeapp.feature.accounts.domain.model

data class Account(
    val id: String,
    val title: String,
    val subtitle: String,
    val createdAt: String,
    val trailTag: String,
    val trailText: String,
    val emoji: String,
)
