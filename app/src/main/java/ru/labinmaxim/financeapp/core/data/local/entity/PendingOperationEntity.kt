package ru.labinmaxim.financeapp.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A queued offline mutation. Drained in [createdAt] order by the sync worker:
 * the matching API call is made, then the op is removed and the target row's
 * [SyncState] reconciled.
 */
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val entityType: EntityType,
    val opType: OpType,
    /** [AccountEntity.localId] or [TransactionEntity.localId] of the target row. */
    val targetLocalId: Long,
    /** Serialized request body for CREATE/UPDATE; null for DELETE. */
    val payloadJson: String? = null,
    val createdAt: Long,
)
