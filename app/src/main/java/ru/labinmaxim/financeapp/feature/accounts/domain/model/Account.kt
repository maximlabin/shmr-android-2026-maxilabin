package ru.labinmaxim.financeapp.feature.accounts.domain.model

data class Account(
    val id: String,
    val title: String,
    val subtitle: String,
    val createdAt: String,
    val trailTag: String,
    val trailText: String,
    val emoji: String,
    /**
     * Balance converted to the user's display currency, e.g. "≈ 4 500 ₽". Empty when the
     * account is already in the display currency (nothing to convert).
     */
    val convertedText: String = "",
)
