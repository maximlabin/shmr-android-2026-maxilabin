package ru.labinmaxim.financeapp.feature.analytics.domain.model

data class AnalyticsCategory(
    val id: String,
    val name: String,
    val amount: Long,
)

data class AnalyticsTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val trailText: String,
    val emoji: String,
)

data class AnalyticsFilters(
    val typeText: String,
    val periodText: String,
    val categoriesText: String,
    val accountText: String,
)
