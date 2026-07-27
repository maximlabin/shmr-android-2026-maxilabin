package ru.labinmaxim.financeapp.feature.income.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.sync.RemoteSync
import ru.labinmaxim.financeapp.core.util.formatMoney
import ru.labinmaxim.financeapp.feature.income.domain.model.Income
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

data class IncomeData(
    val items: List<Income>,
    val totalText: String,
)

/** Offline-first income list for the current month, backed by Room. */
interface IncomeRepository {
    fun observeIncome(): Flow<IncomeData>
    suspend fun refresh()
}

class IncomeRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val remoteSync: RemoteSync,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : IncomeRepository {

    override fun observeIncome(): Flow<IncomeData> = combine(
        transactionDao.observeAll(),
        categoryDao.observeAll(),
        accountDao.observeAll(),
    ) { transactions, categories, accounts ->
        val categoryById = categories.associateBy { it.id }
        val currencyByAccountId = accounts.associate { it.serverId to it.currency }
        val defaultCurrency = accounts.firstOrNull()?.currency ?: DEFAULT_CURRENCY
        val monthStart = LocalDate.now().withDayOfMonth(1).toString()

        val income = transactions
            .filter { it.transactionDate.take(ISO_DATE_LENGTH) >= monthStart }
            .mapNotNull { tx ->
                val category = categoryById[tx.categoryId] ?: return@mapNotNull null
                if (!category.isIncome) return@mapNotNull null
                tx to category
            }
            .sortedByDescending { it.first.transactionDate }

        val total = income.sumOf { it.first.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO }

        IncomeData(
            items = income.map { (tx, category) ->
                tx.toDomain(category, currencyByAccountId[tx.accountId] ?: defaultCurrency)
            },
            totalText = formatMoney(total, defaultCurrency),
        )
    }

    override suspend fun refresh() = withContext(ioDispatcher) {
        val today = LocalDate.now()
        remoteSync.pullAll(
            startDate = today.withDayOfMonth(1).toString(),
            endDate = today.toString(),
        )
    }

    private fun TransactionEntity.toDomain(category: CategoryEntity, currency: String) = Income(
        id = localId.toString(),
        title = category.name,
        subtitle = comment.orEmpty(),
        createdAt = transactionDate,
        trailTag = category.id.toString(),
        trailText = formatMoney(amount, currency),
        emoji = category.emoji,
    )

    private companion object {
        const val DEFAULT_CURRENCY = "RUB"
        const val ISO_DATE_LENGTH = 10
    }
}
