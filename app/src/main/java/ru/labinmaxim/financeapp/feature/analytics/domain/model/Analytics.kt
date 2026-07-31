package ru.labinmaxim.financeapp.feature.analytics.domain.model

data class AnalyticsCategory(
    val id: String,
    val name: String,
    val amount: Long,
    val color: Long,
)

data class AnalyticsTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val trailText: String,
    val emoji: String,
)

enum class AnalyticsType {
    EXPENSES,
    INCOME,
    ALL,
}

enum class AnalyticsPeriod {
    CUSTOM,
    WEEK,
    MONTH,
    QUARTER,
    YEAR,
}

data class AnalyticsCategoryOption(
    val id: String,
    val name: String,
    val emoji: String,
)

data class AnalyticsAccountOption(
    val id: String,
    val name: String,
    val subtitle: String?,
    val emoji: String,
)

/**
 * Suggested period that actually contains data, offered on the empty state.
 * [periodText] is formatted as the CUSTOM range `dd.MM.yyyy – dd.MM.yyyy`, so it
 * can be fed straight back into the existing custom-period flow.
 */
data class AnalyticsDateSuggestion(
    val periodText: String,
    val label: String,
)

data class AnalyticsFilters(
    val type: AnalyticsType,
    val period: AnalyticsPeriod,
    val customPeriodText: String,
    val categoryOptions: List<AnalyticsCategoryOption>,
    val selectedCategoryIds: Set<String>,
    val accountOptions: List<AnalyticsAccountOption>,
    val selectedAccountId: String,
)
