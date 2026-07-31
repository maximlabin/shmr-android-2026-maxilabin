package ru.labinmaxim.financeapp.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE syncState != 'DELETED' ORDER BY transactionDate DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE syncState != 'DELETED' ORDER BY transactionDate DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE localId = :localId LIMIT 1")
    suspend fun getByLocalId(localId: Long): TransactionEntity?

    /** All rows with un-pushed local changes (create/update/delete), incl. DELETED. */
    @Query("SELECT * FROM transactions WHERE syncState != 'SYNCED'")
    suspend fun getPending(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE serverId = :serverId LIMIT 1")
    suspend fun getByServerId(serverId: Int): TransactionEntity?

    @Insert
    suspend fun insert(entity: TransactionEntity): Long

    @Update
    suspend fun update(entity: TransactionEntity)

    @Query("DELETE FROM transactions WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Long)

    /**
     * Server-synced rows whose date falls in [startDate]..[endDate] (compared on the
     * `yyyy-MM-dd` prefix of the ISO timestamp). Used by the pull to prune rows the
     * server no longer returns for that range, without touching offline PENDING/DELETED rows.
     */
    @Query(
        "SELECT * FROM transactions WHERE syncState = 'SYNCED' " +
            "AND substr(transactionDate, 1, 10) BETWEEN :startDate AND :endDate",
    )
    suspend fun getSyncedInRange(startDate: String, endDate: String): List<TransactionEntity>
}
