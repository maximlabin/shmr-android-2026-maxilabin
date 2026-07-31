package ru.labinmaxim.financeapp.feature.analytics.domain.usecase

import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategoryOption
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsDateSuggestion
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType
import javax.inject.Inject

/**
 * Pure business logic for the analytics screen: period math, filtering by type
 * and category, totals and chart aggregation. Performs no I/O — it works on
 * already-fetched domain data, so it is deterministic and easy to unit-test.
 */
class AnalyticsCalculator @Inject constructor() {

    /** Resolves a [period] into an inclusive `startDate..endDate` pair (ISO dates). */
    fun resolveDateRange(period: AnalyticsPeriod, customText: String): Pair<String?, String?> {
        val today = LocalDate.now()
        return when (period) {
            AnalyticsPeriod.WEEK -> today.minusDays(6).toString() to today.toString()
            AnalyticsPeriod.MONTH -> today.withDayOfMonth(1).toString() to today.toString()
            AnalyticsPeriod.QUARTER -> today.minusMonths(3).toString() to today.toString()
            AnalyticsPeriod.YEAR -> today.withDayOfYear(1).toString() to today.toString()
            AnalyticsPeriod.CUSTOM -> parseCustomPeriod(customText)
        }
    }

    /** Categories offered in the filter, narrowed to the ones matching [type]. */
    fun categoryOptions(
        categories: List<AnalyticsSourceCategory>,
        type: AnalyticsType,
    ): List<AnalyticsCategoryOption> = categories
        .filter { matchesType(it.isIncome, type) }
        .map { AnalyticsCategoryOption(id = it.id, name = it.name, emoji = it.emoji) }

    /** Keeps only transactions matching [type] and, if any, the selected categories. */
    fun filter(
        transactions: List<AnalyticsSourceTransaction>,
        type: AnalyticsType,
        selectedCategoryIds: Set<String>,
    ): List<AnalyticsSourceTransaction> = transactions
        .filter { matchesType(it.isIncome, type) }
        .filter { selectedCategoryIds.isEmpty() || it.categoryId in selectedCategoryIds }

    fun total(transactions: List<AnalyticsSourceTransaction>): BigDecimal =
        transactions.fold(BigDecimal.ZERO) { acc, tx -> acc + tx.amount }

    /**
     * Groups transactions by category, binds a stable color to each, and folds
     * every category below [SMALL_CATEGORY_THRESHOLD] of the total into "Другое".
     */
    fun chartCategories(
        transactions: List<AnalyticsSourceTransaction>,
        total: BigDecimal,
    ): List<AnalyticsCategory> {
        val grouped = transactions
            .groupBy { it.categoryId to it.categoryName }
            .map { (key, txList) ->
                Triple(key.first, key.second, txList.fold(BigDecimal.ZERO) { acc, t -> acc + t.amount })
            }
            .sortedByDescending { it.third }

        if (total <= BigDecimal.ZERO) {
            return grouped.mapIndexed { index, (id, name, amount) ->
                AnalyticsCategory(id, name, amount.toLong(), colorForIndex(index))
            }
        }

        val threshold = total.multiply(SMALL_CATEGORY_THRESHOLD)
        val big = grouped.filter { it.third >= threshold }
        val small = grouped.filter { it.third < threshold }

        val result = big.mapIndexed { index, (id, name, amount) ->
            AnalyticsCategory(id, name, amount.toLong(), colorForIndex(index))
        }.toMutableList()

        if (small.isNotEmpty()) {
            val otherAmount = small.fold(BigDecimal.ZERO) { acc, t -> acc + t.third }
            result += AnalyticsCategory(
                id = OTHER_CATEGORY_ID,
                name = OTHER_CATEGORY_NAME,
                amount = otherAmount.toLong(),
                color = OTHER_COLOR,
            )
        }
        return result
    }

    /** Maps filtered transactions to the list rows, newest first, money formatted. */
    fun toTransactions(
        transactions: List<AnalyticsSourceTransaction>,
    ): List<AnalyticsTransaction> = transactions
        .sortedByDescending { it.transactionDate }
        .map { tx ->
            AnalyticsTransaction(
                id = tx.id,
                title = tx.categoryName,
                subtitle = tx.comment,
                trailText = formatMoney(tx.amount, tx.currency),
                emoji = tx.categoryEmoji,
            )
        }

    /**
     * Suggests the month of the most recent transaction as a period that is
     * known to contain data. Returns `null` when [transactions] is empty.
     */
    fun nearestPeriodSuggestion(
        transactions: List<AnalyticsSourceTransaction>,
    ): AnalyticsDateSuggestion? {
        val latest = transactions.maxByOrNull { it.transactionDate } ?: return null
        val date = LocalDate.parse(latest.transactionDate.take(ISO_DATE_LENGTH))
        val start = date.withDayOfMonth(1)
        val end = date.withDayOfMonth(date.lengthOfMonth())
        val text = "${start.format(SUGGESTION_FORMAT)} – ${end.format(SUGGESTION_FORMAT)}"
        return AnalyticsDateSuggestion(periodText = text, label = text)
    }

    private fun matchesType(isIncome: Boolean, type: AnalyticsType): Boolean = when (type) {
        AnalyticsType.EXPENSES -> !isIncome
        AnalyticsType.INCOME -> isIncome
        AnalyticsType.ALL -> true
    }

    private fun parseCustomPeriod(text: String): Pair<String?, String?> {
        val parts = text.split(" – ")
        if (parts.size != 2) return null to null
        return try {
            val inFmt = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            outFmt.format(inFmt.parse(parts[0])!!) to outFmt.format(inFmt.parse(parts[1])!!)
        } catch (_: Exception) {
            null to null
        }
    }

    private fun colorForIndex(index: Int): Long = CHART_PALETTE[index % CHART_PALETTE.size]

    companion object {
        const val OTHER_CATEGORY_ID = "__other__"
        private const val OTHER_CATEGORY_NAME = "Другое"

        // Leading "yyyy-MM-dd" of an ISO transactionDate.
        private const val ISO_DATE_LENGTH = 10
        private val SUGGESTION_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")

        // Categories below this share of the total are folded into "Другое".
        private val SMALL_CATEGORY_THRESHOLD = BigDecimal("0.05")

        private const val OTHER_COLOR = 0xFFBDBDBD

        // Stable palette; a category keeps its color regardless of the legend order.
        private val CHART_PALETTE = listOf(
            0xFFB69DF8, // purple
            0xFF4FD8EB, // teal
            0xFFF48FB1, // pink
            0xFFFFB74D, // orange
            0xFF81C784, // green
            0xFF7986CB, // indigo
            0xFF4DB6AC, // teal dark
            0xFFFF8A65, // deep orange
        )
    }
}
