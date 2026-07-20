package ru.labinmaxim.financeapp.feature.analytics.data.mock

import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction

object AnalyticsMockData {

    val categories: List<AnalyticsCategory> = listOf(
        AnalyticsCategory(id = "repair", name = "Ремонт", amount = 52_898),
        AnalyticsCategory(id = "auto", name = "Авто", amount = 46_285),
        AnalyticsCategory(id = "other", name = "Другое", amount = 33_061),
    )

    val filters = AnalyticsFilters(
        typeText = "Расходы",
        periodText = "20.01.2026 – 05.02.2026",
        categoriesText = "Ремонт, Авто",
        accountText = "Все счета",
    )

    val transactions: List<AnalyticsTransaction> = listOf(
        AnalyticsTransaction(
            id = "1",
            title = "На собачку",
            subtitle = "Джек",
            trailText = "123 322 ₽",
            emoji = "🐶",
        ),
        AnalyticsTransaction(
            id = "2",
            title = "Покупки в магазине",
            subtitle = "Сбербанк",
            trailText = "45 100 ₽",
            emoji = "🛒",
        ),
    )
}
