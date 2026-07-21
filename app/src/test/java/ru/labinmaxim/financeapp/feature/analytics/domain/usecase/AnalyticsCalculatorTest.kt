package ru.labinmaxim.financeapp.feature.analytics.domain.usecase

import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsPeriod
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceCategory
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsSourceTransaction
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType

class AnalyticsCalculatorTest {

    private val calc = AnalyticsCalculator()

    // region resolveDateRange

    @Test
    fun `custom period parses dd_MM_yyyy into ISO range`() {
        val (start, end) = calc.resolveDateRange(AnalyticsPeriod.CUSTOM, "01.02.2026 – 15.02.2026")
        assertEquals("2026-02-01", start)
        assertEquals("2026-02-15", end)
    }

    @Test
    fun `custom period with wrong separator yields nulls`() {
        val (start, end) = calc.resolveDateRange(AnalyticsPeriod.CUSTOM, "01.02.2026 - 15.02.2026")
        assertNull(start)
        assertNull(end)
    }

    @Test
    fun `custom period with unparseable date yields nulls`() {
        val (start, end) = calc.resolveDateRange(AnalyticsPeriod.CUSTOM, "notadate – 15.02.2026")
        assertNull(start)
        assertNull(end)
    }

    @Test
    fun `month period spans from first day of month to today`() {
        val today = LocalDate.now()
        val (start, end) = calc.resolveDateRange(AnalyticsPeriod.MONTH, "")
        assertEquals(today.withDayOfMonth(1).toString(), start)
        assertEquals(today.toString(), end)
    }

    // endregion

    // region categoryOptions

    @Test
    fun `categoryOptions for EXPENSES keeps only expense categories`() {
        val options = calc.categoryOptions(sampleCategories, AnalyticsType.EXPENSES)
        assertEquals(listOf("food", "rent"), options.map { it.id })
    }

    @Test
    fun `categoryOptions for INCOME keeps only income categories`() {
        val options = calc.categoryOptions(sampleCategories, AnalyticsType.INCOME)
        assertEquals(listOf("salary"), options.map { it.id })
    }

    @Test
    fun `categoryOptions for ALL keeps every category`() {
        val options = calc.categoryOptions(sampleCategories, AnalyticsType.ALL)
        assertEquals(3, options.size)
    }

    // endregion

    // region filter

    @Test
    fun `filter by type drops the other type`() {
        val txs = listOf(
            tx(id = "1", isIncome = false, amount = "100"),
            tx(id = "2", isIncome = true, amount = "200"),
        )
        val result = calc.filter(txs, AnalyticsType.EXPENSES, emptySet())
        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun `filter with empty category set keeps all matching type`() {
        val txs = listOf(
            tx(id = "1", categoryId = "a"),
            tx(id = "2", categoryId = "b"),
        )
        val result = calc.filter(txs, AnalyticsType.EXPENSES, emptySet())
        assertEquals(2, result.size)
    }

    @Test
    fun `filter keeps only selected categories`() {
        val txs = listOf(
            tx(id = "1", categoryId = "a"),
            tx(id = "2", categoryId = "b"),
            tx(id = "3", categoryId = "c"),
        )
        val result = calc.filter(txs, AnalyticsType.EXPENSES, setOf("a", "c"))
        assertEquals(listOf("1", "3"), result.map { it.id })
    }

    // endregion

    // region total

    @Test
    fun `total sums amounts`() {
        val txs = listOf(tx(amount = "10.50"), tx(amount = "4.50"))
        assertEquals(0, BigDecimal("15.00").compareTo(calc.total(txs)))
    }

    @Test
    fun `total of empty list is zero`() {
        assertEquals(0, BigDecimal.ZERO.compareTo(calc.total(emptyList())))
    }

    // endregion

    // region chartCategories

    @Test
    fun `chartCategories folds categories below five percent into Другое`() {
        val txs = listOf(
            tx(id = "1", categoryId = "big", categoryName = "Big", amount = "90"),
            tx(id = "2", categoryId = "mid", categoryName = "Mid", amount = "8"),
            tx(id = "3", categoryId = "tiny", categoryName = "Tiny", amount = "2"),
        )
        val result = calc.chartCategories(txs, BigDecimal("100"))

        assertEquals(listOf("big", "mid", AnalyticsCalculator.OTHER_CATEGORY_ID), result.map { it.id })
        val other = result.last()
        assertEquals("Другое", other.name)
        assertEquals(2L, other.amount)
    }

    @Test
    fun `chartCategories sums transactions sharing a category`() {
        val txs = listOf(
            tx(id = "1", categoryId = "a", categoryName = "A", amount = "30"),
            tx(id = "2", categoryId = "a", categoryName = "A", amount = "20"),
            tx(id = "3", categoryId = "b", categoryName = "B", amount = "50"),
        )
        val result = calc.chartCategories(txs, BigDecimal("100")).associateBy { it.id }

        assertEquals(2, result.size)
        assertEquals(50L, result.getValue("a").amount)
        assertEquals(50L, result.getValue("b").amount)
    }

    @Test
    fun `chartCategories with zero total returns every category without folding`() {
        val txs = listOf(
            tx(id = "1", categoryId = "a", amount = "0"),
            tx(id = "2", categoryId = "b", amount = "0"),
        )
        val result = calc.chartCategories(txs, BigDecimal.ZERO)

        assertEquals(2, result.size)
        assertTrue(result.none { it.id == AnalyticsCalculator.OTHER_CATEGORY_ID })
    }

    // endregion

    // region toTransactions

    @Test
    fun `toTransactions orders newest first and formats money`() {
        val txs = listOf(
            tx(id = "old", amount = "100", date = "2026-07-01"),
            tx(id = "new", amount = "200", date = "2026-07-15"),
        )
        val rows = calc.toTransactions(txs)

        assertEquals(listOf("new", "old"), rows.map { it.id })
        assertEquals("200 ₽", rows.first().trailText)
    }

    @Test
    fun `toTransactions maps category name, comment and emoji`() {
        val row = calc.toTransactions(
            listOf(tx(categoryName = "Groceries", comment = "Lidl", categoryEmoji = "🛒")),
        ).single()

        assertEquals("Groceries", row.title)
        assertEquals("Lidl", row.subtitle)
        assertEquals("🛒", row.emoji)
    }

    // endregion

    // region nearestPeriodSuggestion

    @Test
    fun `nearestPeriodSuggestion returns the month of the most recent transaction`() {
        val txs = listOf(
            tx(id = "1", date = "2026-03-05"),
            tx(id = "2", date = "2026-05-20"),
            tx(id = "3", date = "2026-01-10"),
        )
        val suggestion = calc.nearestPeriodSuggestion(txs)
        assertEquals("01.05.2026 – 31.05.2026", suggestion?.periodText)
    }

    @Test
    fun `nearestPeriodSuggestion handles ISO datetime strings`() {
        val txs = listOf(tx(date = "2026-02-14T16:27:42.836774Z"))
        val suggestion = calc.nearestPeriodSuggestion(txs)
        assertEquals("01.02.2026 – 28.02.2026", suggestion?.periodText)
    }

    @Test
    fun `nearestPeriodSuggestion is null for empty input`() {
        assertNull(calc.nearestPeriodSuggestion(emptyList()))
    }

    // endregion

    private val sampleCategories = listOf(
        AnalyticsSourceCategory(id = "food", name = "Food", emoji = "🍔", isIncome = false),
        AnalyticsSourceCategory(id = "rent", name = "Rent", emoji = "🏠", isIncome = false),
        AnalyticsSourceCategory(id = "salary", name = "Salary", emoji = "💰", isIncome = true),
    )

    private fun tx(
        id: String = "1",
        categoryId: String = "c1",
        categoryName: String = "Cat",
        categoryEmoji: String = "🍔",
        isIncome: Boolean = false,
        amount: String = "0",
        currency: String = "RUB",
        comment: String = "",
        date: String = "2026-07-01",
    ) = AnalyticsSourceTransaction(
        id = id,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryEmoji = categoryEmoji,
        isIncome = isIncome,
        amount = BigDecimal(amount),
        currency = currency,
        comment = comment,
        transactionDate = date,
    )
}
