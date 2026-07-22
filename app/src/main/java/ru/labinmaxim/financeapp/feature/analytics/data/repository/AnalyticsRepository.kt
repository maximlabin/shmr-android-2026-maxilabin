package ru.labinmaxim.financeapp.feature.analytics.data.repository

import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.network.ApiClient
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.dto.AccountDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsAccountOption
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategoryOption
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsDateSuggestion
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType
import ru.labinmaxim.financeapp.feature.analytics.domain.usecase.AnalyticsCalculator

data class AnalyticsResult(
    val totalText: String,
    val categories: List<AnalyticsCategory>,
    val transactions: List<AnalyticsTransaction>,
    val accountOptions: List<AnalyticsAccountOption>,
    val categoryOptions: List<AnalyticsCategoryOption>,
)

/**
 * Fetches accounts, categories and transactions from the API, maps DTOs to
 * domain input, and delegates all calculations to [AnalyticsCalculator]. Holds
 * no business rules itself.
 */
class AnalyticsRepository(
    private val api: FinanceApi = ApiClient.api,
    private val calculator: AnalyticsCalculator = AnalyticsCalculator(),
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    suspend fun load(
        type: AnalyticsType,
        period: AnalyticsPeriod,
        customPeriodText: String,
        selectedAccountId: String,
        selectedCategoryIds: Set<String>,
    ): AnalyticsResult = withContext(defaultDispatcher) {
        val (startDate, endDate) = calculator.resolveDateRange(period, customPeriodText)
        val accounts = api.getAccounts()
        val allCategories = api.getCategories()

        val accountOptions = listOf(
            AnalyticsAccountOption(id = ALL_ID, name = "Все счета", subtitle = null, emoji = "💳"),
        ) + accounts.map { a ->
            AnalyticsAccountOption(id = a.id.toString(), name = a.name, subtitle = a.currency, emoji = a.emoji)
        }

        val categoryOptions = calculator.categoryOptions(
            categories = allCategories.map { c ->
                AnalyticsSourceCategory(id = c.id.toString(), name = c.name, emoji = c.emoji, isIncome = c.isIncome)
            },
            type = type,
        )

        val source = fetchSource(targetAccounts(accounts, selectedAccountId), startDate, endDate)

        val filtered = calculator.filter(source, type, selectedCategoryIds)
        val total = calculator.total(filtered)
        val currency = accounts.firstOrNull()?.currency ?: DEFAULT_CURRENCY

        AnalyticsResult(
            totalText = formatMoney(total, currency),
            categories = calculator.chartCategories(filtered, total),
            transactions = calculator.toTransactions(filtered),
            accountOptions = accountOptions,
            categoryOptions = categoryOptions,
        )
    }

    /**
     * Looks across a wide window for the most recent transaction of [type] and
     * suggests its month, so the empty state can point the user at real data.
     * Returns `null` when there is no matching data at all.
     */
    suspend fun findNearestPeriod(
        type: AnalyticsType,
        selectedAccountId: String,
    ): AnalyticsDateSuggestion? = withContext(defaultDispatcher) {
        val accounts = api.getAccounts()
        val today = LocalDate.now()
        val source = fetchSource(
            accounts = targetAccounts(accounts, selectedAccountId),
            startDate = today.minusYears(SEARCH_WINDOW_YEARS).toString(),
            endDate = today.toString(),
        )
        val matching = calculator.filter(source, type, emptySet())
        calculator.nearestPeriodSuggestion(matching)
    }

    private fun targetAccounts(accounts: List<AccountDto>, selectedAccountId: String): List<AccountDto> =
        if (selectedAccountId == ALL_ID) accounts
        else accounts.filter { it.id.toString() == selectedAccountId }

    private suspend fun fetchSource(
        accounts: List<AccountDto>,
        startDate: String?,
        endDate: String?,
    ): List<AnalyticsSourceTransaction> = accounts
        .flatMap { account ->
            api.getTransactionsForPeriod(accountId = account.id, startDate = startDate, endDate = endDate)
        }
        .map { it.toSource() }

    private fun TransactionResponseDto.toSource(): AnalyticsSourceTransaction = AnalyticsSourceTransaction(
        id = id.toString(),
        categoryId = category.id.toString(),
        categoryName = category.name,
        categoryEmoji = category.emoji,
        isIncome = category.isIncome,
        amount = amount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
        currency = account.currency,
        comment = comment.orEmpty(),
        transactionDate = transactionDate,
    )

    companion object {
        const val ALL_ID = "all"
        private const val DEFAULT_CURRENCY = "RUB"

        // How far back the empty-state search looks for the nearest data.
        private const val SEARCH_WINDOW_YEARS = 5L
    }
}
