package ru.labinmaxim.financeapp.feature.analytics.data.repository

import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.sync.RemoteSync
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
 * Offline-first analytics source. Reads accounts, categories and transactions
 * from Room (SSOT), maps entities to the calculator's domain input, and delegates
 * all number-crunching to [AnalyticsCalculator]. [refresh] pulls a wide window
 * from the network into Room so the empty-state search has history to work with.
 */
interface AnalyticsRepository {
    suspend fun refresh()

    suspend fun load(
        type: AnalyticsType,
        period: AnalyticsPeriod,
        customPeriodText: String,
        selectedAccountId: String,
        selectedCategoryIds: Set<String>,
    ): AnalyticsResult

    suspend fun findNearestPeriod(
        type: AnalyticsType,
        selectedAccountId: String,
    ): AnalyticsDateSuggestion?

    companion object {
        const val ALL_ID = "all"
    }
}

class AnalyticsRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
    private val remoteSync: RemoteSync,
    private val calculator: AnalyticsCalculator,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AnalyticsRepository {

    override suspend fun refresh() = withContext(ioDispatcher) {
        val today = LocalDate.now()
        remoteSync.pullAll(
            startDate = today.minusYears(SEARCH_WINDOW_YEARS).toString(),
            endDate = today.toString(),
        )
    }

    override suspend fun load(
        type: AnalyticsType,
        period: AnalyticsPeriod,
        customPeriodText: String,
        selectedAccountId: String,
        selectedCategoryIds: Set<String>,
    ): AnalyticsResult = withContext(ioDispatcher) {
        val (startDate, endDate) = calculator.resolveDateRange(period, customPeriodText)
        val accounts = accountDao.getAll()
        val categories = categoryDao.getAll()

        val accountOptions = listOf(
            AnalyticsAccountOption(id = AnalyticsRepository.ALL_ID, name = "Все счета", subtitle = null, emoji = "💳"),
        ) + accounts.map { a ->
            AnalyticsAccountOption(
                id = a.serverId?.toString() ?: a.localId.toString(),
                name = a.name,
                subtitle = a.currency,
                emoji = a.emoji,
            )
        }

        val categoryOptions = calculator.categoryOptions(
            categories = categories.map { c ->
                AnalyticsSourceCategory(id = c.id.toString(), name = c.name, emoji = c.emoji, isIncome = c.isIncome)
            },
            type = type,
        )

        val source = fetchSource(accounts, categories, selectedAccountId, startDate, endDate)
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

    override suspend fun findNearestPeriod(
        type: AnalyticsType,
        selectedAccountId: String,
    ): AnalyticsDateSuggestion? = withContext(ioDispatcher) {
        val accounts = accountDao.getAll()
        val categories = categoryDao.getAll()
        val today = LocalDate.now()
        val source = fetchSource(
            accounts = accounts,
            categories = categories,
            selectedAccountId = selectedAccountId,
            startDate = today.minusYears(SEARCH_WINDOW_YEARS).toString(),
            endDate = today.toString(),
        )
        val matching = calculator.filter(source, type, emptySet())
        calculator.nearestPeriodSuggestion(matching)
    }

    private suspend fun fetchSource(
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
        selectedAccountId: String,
        startDate: String?,
        endDate: String?,
    ): List<AnalyticsSourceTransaction> {
        val categoryById = categories.associateBy { it.id }
        val currencyByServerId = accounts.associate { it.serverId to it.currency }
        val defaultCurrency = accounts.firstOrNull()?.currency ?: DEFAULT_CURRENCY

        return transactionDao.getAll()
            .asSequence()
            .filter { tx -> selectedAccountId == AnalyticsRepository.ALL_ID || tx.accountId.toString() == selectedAccountId }
            .filter { tx -> inRange(tx.transactionDate, startDate, endDate) }
            .mapNotNull { tx ->
                val category = categoryById[tx.categoryId] ?: return@mapNotNull null
                AnalyticsSourceTransaction(
                    id = tx.localId.toString(),
                    categoryId = category.id.toString(),
                    categoryName = category.name,
                    categoryEmoji = category.emoji,
                    isIncome = category.isIncome,
                    amount = tx.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    currency = currencyByServerId[tx.accountId] ?: defaultCurrency,
                    comment = tx.comment.orEmpty(),
                    transactionDate = tx.transactionDate,
                )
            }
            .toList()
    }

    private fun inRange(date: String, startDate: String?, endDate: String?): Boolean {
        val d = date.take(ISO_DATE_LENGTH)
        if (startDate != null && d < startDate) return false
        if (endDate != null && d > endDate) return false
        return true
    }

    private companion object {
        const val DEFAULT_CURRENCY = "RUB"
        const val ISO_DATE_LENGTH = 10
        const val SEARCH_WINDOW_YEARS = 5L
    }
}
