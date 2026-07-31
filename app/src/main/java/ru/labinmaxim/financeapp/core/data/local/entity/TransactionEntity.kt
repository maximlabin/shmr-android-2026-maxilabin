package ru.labinmaxim.financeapp.core.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["serverId"], unique = true)],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val serverId: Int? = null,
    /**
     * Local row id of the owning account. Lets sync resolve the account's server
     * id even when the account itself was created offline (its [serverId] is only
     * assigned once its own CREATE op is pushed). Null for rows pulled from the
     * server, where [accountId] is already the real server id.
     */
    val accountLocalId: Long? = null,
    /** Server id of the owning account (0 until an offline account is synced). */
    val accountId: Int,
    /** Server id of the category. */
    val categoryId: Int,
    val amount: String,
    val transactionDate: String,
    val comment: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val syncState: SyncState = SyncState.SYNCED,
)
