package ru.labinmaxim.financeapp.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity

@Dao
interface PendingOperationDao {

    @Query("SELECT * FROM pending_operations ORDER BY createdAt, localId")
    suspend fun getAllOrdered(): List<PendingOperationEntity>

    @Query("SELECT COUNT(*) FROM pending_operations")
    suspend fun count(): Int

    @Insert
    suspend fun insert(entity: PendingOperationEntity): Long

    @Query("DELETE FROM pending_operations WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Long)

    @Query("DELETE FROM pending_operations WHERE entityType = :entityType AND targetLocalId = :targetLocalId")
    suspend fun deleteForTarget(entityType: EntityType, targetLocalId: Long)
}
