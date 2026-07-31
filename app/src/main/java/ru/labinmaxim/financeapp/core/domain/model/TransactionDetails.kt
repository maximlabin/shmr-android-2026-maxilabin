package ru.labinmaxim.financeapp.core.domain.model

/**
 * Full, editable state of a single transaction, resolved from Room. Used by the
 * add/edit screen (Wave 2). [localId] is the stable local key; [serverId] is null
 * for transactions created offline that have not synced yet.
 */
data class TransactionDetails(
    val localId: Long,
    val serverId: Int?,
    val accountLocalId: Long?,
    val accountId: Int,
    val accountName: String,
    val currency: String,
    val categoryId: Int,
    val categoryName: String,
    val categoryEmoji: String,
    val isIncome: Boolean,
    val amount: String,
    val transactionDate: String,
    val comment: String?,
)
