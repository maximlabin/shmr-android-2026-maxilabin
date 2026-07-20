package ru.labinmaxim.financeapp.feature.expenses.data.repository

import ru.labinmaxim.financeapp.core.network.ApiClient
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses
import java.math.BigDecimal
import java.time.LocalDate

data class ExpensesData(
    val items: List<Expenses>,
    val totalText: String,
)

class ExpensesRepository(
    private val api: FinanceApi = ApiClient.api,
) {

    suspend fun getExpensesForCurrentMonth(): ExpensesData {
        val account = api.getAccounts().firstOrNull()
            ?: return ExpensesData(items = emptyList(), totalText = formatMoney(BigDecimal.ZERO, "RUB"))

        val today = LocalDate.now()
        val transactions = api.getTransactionsForPeriod(
            accountId = account.id,
            startDate = today.withDayOfMonth(1).toString(),
            endDate = today.toString(),
        )

        val expenses = transactions
            .filter { !it.category.isIncome }
            .sortedByDescending { it.transactionDate }

        val total = expenses.sumOf { it.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO }

        return ExpensesData(
            items = expenses.map { it.toDomain() },
            totalText = formatMoney(total, account.currency),
        )
    }

    private fun TransactionResponseDto.toDomain() = Expenses(
        id = id.toString(),
        title = category.name,
        subtitle = comment.orEmpty(),
        createdAt = transactionDate,
        trailTag = category.id.toString(),
        trailText = formatMoney(amount, account.currency),
        emoji = category.emoji,
    )
}
