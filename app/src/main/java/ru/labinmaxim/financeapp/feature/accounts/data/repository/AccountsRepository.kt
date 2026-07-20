package ru.labinmaxim.financeapp.feature.accounts.data.repository

import ru.labinmaxim.financeapp.core.network.ApiClient
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.dto.AccountDto
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account
import java.math.BigDecimal

data class AccountsData(
    val items: List<Account>,
    val totalText: String,
)

class AccountsRepository(
    private val api: FinanceApi = ApiClient.api,
) {

    suspend fun getAccounts(): AccountsData {
        val accounts = api.getAccounts()
        val currency = accounts.firstOrNull()?.currency ?: "RUB"
        val total = accounts.sumOf { it.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO }
        return AccountsData(
            items = accounts.map { it.toDomain() },
            totalText = formatMoney(total, currency),
        )
    }

    private fun AccountDto.toDomain() = Account(
        id = id.toString(),
        title = name,
        subtitle = currency,
        createdAt = createdAt,
        trailTag = currency,
        trailText = formatMoney(balance, currency),
        emoji = emoji,
    )
}
