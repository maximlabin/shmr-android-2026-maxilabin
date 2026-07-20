package ru.labinmaxim.financeapp.feature.income.data.repository

import ru.labinmaxim.financeapp.core.network.ApiClient
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.income.domain.model.Income
import java.math.BigDecimal
import java.time.LocalDate

data class IncomeData(
    val items: List<Income>,
    val totalText: String,
)

class IncomeRepository(
    private val api: FinanceApi = ApiClient.api,
) {

    suspend fun getIncomeForCurrentMonth(): IncomeData {
        val account = api.getAccounts().firstOrNull()
            ?: return IncomeData(items = emptyList(), totalText = formatMoney(BigDecimal.ZERO, "RUB"))

        val today = LocalDate.now()
        val transactions = api.getTransactionsForPeriod(
            accountId = account.id,
            startDate = today.withDayOfMonth(1).toString(),
            endDate = today.toString(),
        )

        val income = transactions
            .filter { it.category.isIncome }
            .sortedByDescending { it.transactionDate }

        val total = income.sumOf { it.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO }

        return IncomeData(
            items = income.map { it.toDomain() },
            totalText = formatMoney(total, account.currency),
        )
    }

    private fun TransactionResponseDto.toDomain() = Income(
        id = id.toString(),
        title = category.name,
        subtitle = comment.orEmpty(),
        createdAt = transactionDate,
        trailTag = category.id.toString(),
        trailText = formatMoney(amount, account.currency),
        emoji = category.emoji,
    )
}
