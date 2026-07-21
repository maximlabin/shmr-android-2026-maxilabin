package ru.labinmaxim.financeapp.feature.analytics.domain.model

import java.math.BigDecimal

/**
 * Domain-side input for the analytics calculations, mapped from network DTOs by
 * the repository. Keeping these separate lets [ru.labinmaxim.financeapp.feature
 * .analytics.domain.usecase.AnalyticsCalculator] stay independent of the network layer.
 */
data class AnalyticsSourceCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val isIncome: Boolean,
)

data class AnalyticsSourceTransaction(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val categoryEmoji: String,
    val isIncome: Boolean,
    val amount: BigDecimal,
    val currency: String,
    val comment: String,
    val transactionDate: String,
)
