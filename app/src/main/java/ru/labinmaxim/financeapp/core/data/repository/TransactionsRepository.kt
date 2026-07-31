package ru.labinmaxim.financeapp.core.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.domain.model.TransactionDetails
import ru.labinmaxim.financeapp.core.sync.SyncManager
import java.math.BigDecimal
import java.time.Instant
import javax.inject.Inject

/**
 * Offline-first mutation hub for transactions (add/edit/delete on Wave 2).
 * Every mutation is applied optimistically to Room and queued for the server;
 * the observing lists (`ExpensesRepository`/`IncomeRepository`) update via Flow.
 */
interface TransactionsRepository {
    suspend fun getTransaction(localId: Long): TransactionDetails?

    suspend fun createTransaction(
        accountId: Int,
        accountLocalId: Long,
        categoryId: Int,
        amount: String,
        transactionDate: String,
        comment: String?,
    )

    suspend fun updateTransaction(
        localId: Long,
        accountId: Int,
        accountLocalId: Long,
        categoryId: Int,
        amount: String,
        transactionDate: String,
        comment: String?,
    )

    suspend fun deleteTransaction(localId: Long)
}

class TransactionsRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val pendingDao: PendingOperationDao,
    private val syncManager: SyncManager,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : TransactionsRepository {

    override suspend fun getTransaction(localId: Long): TransactionDetails? = withContext(ioDispatcher) {
        val entity = transactionDao.getByLocalId(localId) ?: return@withContext null
        val category = categoryDao.getAll().firstOrNull { it.id == entity.categoryId }
        val account = entity.accountLocalId?.let { accountDao.getByLocalId(it) }
            ?: accountDao.getByServerId(entity.accountId)
        TransactionDetails(
            localId = entity.localId,
            serverId = entity.serverId,
            accountLocalId = entity.accountLocalId ?: account?.localId,
            accountId = entity.accountId,
            accountName = account?.name.orEmpty(),
            currency = account?.currency ?: DEFAULT_CURRENCY,
            categoryId = entity.categoryId,
            categoryName = category?.name.orEmpty(),
            categoryEmoji = category?.emoji.orEmpty(),
            isIncome = category?.isIncome ?: false,
            amount = entity.amount,
            transactionDate = entity.transactionDate,
            comment = entity.comment,
        )
    }

    override suspend fun createTransaction(
        accountId: Int,
        accountLocalId: Long,
        categoryId: Int,
        amount: String,
        transactionDate: String,
        comment: String?,
    ) = withContext(ioDispatcher) {
        val now = Instant.now().toString()
        val localId = transactionDao.insert(
            TransactionEntity(
                serverId = null,
                accountLocalId = accountLocalId,
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                transactionDate = transactionDate,
                comment = comment,
                createdAt = now,
                updatedAt = now,
                syncState = SyncState.PENDING,
            ),
        )
        enqueue(OpType.CREATE, localId)
        adjustBalance(accountLocalId, accountId, signedAmount(amount, isIncomeCategory(categoryId)))
        syncManager.requestSync()
    }

    override suspend fun updateTransaction(
        localId: Long,
        accountId: Int,
        accountLocalId: Long,
        categoryId: Int,
        amount: String,
        transactionDate: String,
        comment: String?,
    ) = withContext(ioDispatcher) {
        val existing = transactionDao.getByLocalId(localId) ?: return@withContext
        // Offline-optimistic balance: undo the previous effect, apply the new one
        // (account and/or income-vs-expense may have changed).
        adjustBalance(
            existing.accountLocalId,
            existing.accountId,
            signedAmount(existing.amount, isIncomeCategory(existing.categoryId)).negate(),
        )
        adjustBalance(accountLocalId, accountId, signedAmount(amount, isIncomeCategory(categoryId)))
        transactionDao.update(
            existing.copy(
                accountLocalId = accountLocalId,
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                transactionDate = transactionDate,
                comment = comment,
                updatedAt = Instant.now().toString(),
                syncState = SyncState.PENDING,
            ),
        )
        enqueue(OpType.UPDATE, localId)
        syncManager.requestSync()
    }

    override suspend fun deleteTransaction(localId: Long) = withContext(ioDispatcher) {
        val existing = transactionDao.getByLocalId(localId) ?: return@withContext
        // Offline-optimistic balance: undo this transaction's effect.
        adjustBalance(
            existing.accountLocalId,
            existing.accountId,
            signedAmount(existing.amount, isIncomeCategory(existing.categoryId)).negate(),
        )
        if (existing.serverId == null) {
            pendingDao.deleteForTarget(EntityType.TRANSACTION, localId)
            transactionDao.deleteByLocalId(localId)
        } else {
            transactionDao.update(existing.copy(syncState = SyncState.DELETED))
            enqueue(OpType.DELETE, localId)
            syncManager.requestSync()
        }
    }

    private suspend fun isIncomeCategory(categoryId: Int): Boolean =
        categoryDao.getAll().firstOrNull { it.id == categoryId }?.isIncome ?: false

    /** Positive for income, negative for expense; a malformed amount contributes zero. */
    private fun signedAmount(amount: String, isIncome: Boolean): BigDecimal {
        val magnitude = amount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        return if (isIncome) magnitude else magnitude.negate()
    }

    /**
     * Optimistically applies [delta] to the owning account's cached balance so the UI
     * stays consistent offline. It stays a local cache value (the row's [SyncState] is
     * left as-is) — the next successful pull reconciles it with the server.
     */
    private suspend fun adjustBalance(accountLocalId: Long?, accountId: Int, delta: BigDecimal) {
        if (delta.signum() == 0) return
        val account = accountLocalId?.let { accountDao.getByLocalId(it) }
            ?: accountDao.getByServerId(accountId)
            ?: return
        val newBalance = (account.balance.toBigDecimalOrNull() ?: BigDecimal.ZERO) + delta
        accountDao.update(account.copy(balance = newBalance.toPlainString()))
    }

    private suspend fun enqueue(opType: OpType, targetLocalId: Long) {
        pendingDao.insert(
            PendingOperationEntity(
                entityType = EntityType.TRANSACTION,
                opType = opType,
                targetLocalId = targetLocalId,
                payloadJson = null,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    private companion object {
        const val DEFAULT_CURRENCY = "RUB"
    }
}
