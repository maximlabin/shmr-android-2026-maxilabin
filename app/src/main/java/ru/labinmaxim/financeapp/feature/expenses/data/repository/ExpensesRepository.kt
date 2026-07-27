package ru.labinmaxim.financeapp.feature.expenses.data.repository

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
import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

data class ExpensesData(
    val items: List<Expenses>,
    val totalText: String,
)

/** Offline-first expenses list for the current month, backed by Room. */
interface ExpensesRepository {
    fun observeExpenses(): Flow<ExpensesData>
    suspend fun refresh()
}

class ExpensesRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val remoteSync: RemoteSync,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ExpensesRepository {

    override fun observeExpenses(): Flow<ExpensesData> = combine(
        transactionDao.observeAll(),
        categoryDao.observeAll(),
        accountDao.observeAll(),
    ) { transactions, categories, accounts ->
        val categoryById = categories.associateBy { it.id }
        val currencyByAccountId = accounts.associate { it.serverId to it.currency }
        val defaultCurrency = accounts.firstOrNull()?.currency ?: DEFAULT_CURRENCY
        val monthStart = LocalDate.now().withDayOfMonth(1).toString()

        val expenses = transactions
            .filter { it.transactionDate.take(ISO_DATE_LENGTH) >= monthStart }
            .mapNotNull { tx ->
                val category = categoryById[tx.categoryId] ?: return@mapNotNull null
                if (category.isIncome) return@mapNotNull null
                tx to category
            }
            .sortedByDescending { it.first.transactionDate }

        val total = expenses.sumOf { it.first.amount.toBigDecimalOrNull() ?: BigDecimal.ZERO }

        ExpensesData(
            items = expenses.map { (tx, category) ->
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

    private fun TransactionEntity.toDomain(category: CategoryEntity, currency: String) = Expenses(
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
