package ru.labinmaxim.financeapp.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity

@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts WHERE syncState != 'DELETED' ORDER BY localId")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE syncState != 'DELETED' ORDER BY localId")
    suspend fun getAll(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE localId = :localId LIMIT 1")
    suspend fun getByLocalId(localId: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE serverId = :serverId LIMIT 1")
    suspend fun getByServerId(serverId: Int): AccountEntity?

    /** All server-synced accounts — used by the pull to prune ones the server dropped. */
    @Query("SELECT * FROM accounts WHERE syncState = 'SYNCED'")
    suspend fun getSynced(): List<AccountEntity>

    @Insert
    suspend fun insert(entity: AccountEntity): Long

    @Update
    suspend fun update(entity: AccountEntity)

    @Query("DELETE FROM accounts WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Long)
}
