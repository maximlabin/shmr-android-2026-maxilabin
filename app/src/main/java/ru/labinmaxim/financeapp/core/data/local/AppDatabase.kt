package ru.labinmaxim.financeapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.labinmaxim.financeapp.core.data.local.dao.AccountDao
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.dao.PendingOperationDao
import ru.labinmaxim.financeapp.core.data.local.dao.TransactionDao
import ru.labinmaxim.financeapp.core.data.local.entity.AccountEntity
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.core.data.local.entity.PendingOperationEntity
import ru.labinmaxim.financeapp.core.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        CategoryEntity::class,
        PendingOperationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun pendingOperationDao(): PendingOperationDao

    companion object {
        const val NAME = "finance.db"
    }
}
