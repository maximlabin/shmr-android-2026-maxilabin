package ru.labinmaxim.financeapp.feature.analytics.data.mock

import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsAccountOption
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategoryOption
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsFilters
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType

object AnalyticsMockData {

    private val expenseCategories: List<AnalyticsCategory> = listOf(
        AnalyticsCategory(id = "repair", name = "Ремонт", amount = 52_898, color = 0xFFB69DF8),
        AnalyticsCategory(id = "auto", name = "Авто", amount = 46_285, color = 0xFF4FD8EB),
        AnalyticsCategory(id = "other", name = "Другое", amount = 33_061, color = 0xFFF48FB1),
    )

    private val incomeCategories: List<AnalyticsCategory> = listOf(
        AnalyticsCategory(id = "salary", name = "Зарплата", amount = 150_000, color = 0xFFB69DF8),
        AnalyticsCategory(id = "sidejob", name = "Подработка", amount = 20_000, color = 0xFF4FD8EB),
    )

    private val expenseTransactions: List<AnalyticsTransaction> = listOf(
        AnalyticsTransaction(
            id = "e1",
            title = "На собачку",
            subtitle = "Джек",
            trailText = "123 322 ₽",
            emoji = "🐶",
        ),
        AnalyticsTransaction(
            id = "e2",
            title = "Покупки в магазине",
            subtitle = "Сбербанк",
            trailText = "45 100 ₽",
            emoji = "🛒",
        ),
    )

    private val incomeTransactions: List<AnalyticsTransaction> = listOf(
        AnalyticsTransaction(
            id = "i1",
            title = "Зарплата",
            subtitle = "Основная работа",
            trailText = "150 000 ₽",
            emoji = "💰",
        ),
        AnalyticsTransaction(
            id = "i2",
            title = "Подработка",
            subtitle = "Фриланс",
            trailText = "20 000 ₽",
            emoji = "💻",
        ),
    )

    val categories: List<AnalyticsCategory> = expenseCategories

    val transactions: List<AnalyticsTransaction> = expenseTransactions

    val categoryOptions: List<AnalyticsCategoryOption> = listOf(
        AnalyticsCategoryOption(id = "repair", name = "Ремонт", emoji = "🔧"),
        AnalyticsCategoryOption(id = "auto", name = "Авто", emoji = "🚗"),
        AnalyticsCategoryOption(id = "other", name = "Другое", emoji = "📦"),
        AnalyticsCategoryOption(id = "products", name = "Продукты", emoji = "🍎"),
        AnalyticsCategoryOption(id = "transport", name = "Транспорт", emoji = "🚌"),
    )

    val accountOptions: List<AnalyticsAccountOption> = listOf(
        AnalyticsAccountOption(id = "all", name = "Все счета", subtitle = null, emoji = "💳"),
        AnalyticsAccountOption(id = "sber", name = "Сбербанк", subtitle = "Дебетовая карта", emoji = "🏦"),
        AnalyticsAccountOption(id = "tinkoff", name = "Тинькофф", subtitle = null, emoji = "💳"),
        AnalyticsAccountOption(id = "cash", name = "Наличные", subtitle = null, emoji = "💵"),
    )

    val filters = AnalyticsFilters(
        type = AnalyticsType.EXPENSES,
        period = AnalyticsPeriod.CUSTOM,
        customPeriodText = "20.01.2026 – 05.02.2026",
        categoryOptions = categoryOptions,
        selectedCategoryIds = setOf("repair", "auto"),
        accountOptions = accountOptions,
        selectedAccountId = "all",
    )

    fun categoriesFor(type: AnalyticsType): List<AnalyticsCategory> = when (type) {
        AnalyticsType.EXPENSES -> expenseCategories
        AnalyticsType.INCOME -> incomeCategories
        AnalyticsType.ALL -> expenseCategories + incomeCategories
    }

    fun transactionsFor(type: AnalyticsType): List<AnalyticsTransaction> = when (type) {
        AnalyticsType.EXPENSES -> expenseTransactions
        AnalyticsType.INCOME -> incomeTransactions
        AnalyticsType.ALL -> expenseTransactions + incomeTransactions
    }
}
