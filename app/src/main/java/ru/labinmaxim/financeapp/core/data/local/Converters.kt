package ru.labinmaxim.financeapp.core.data.local

import androidx.room.TypeConverter
import ru.labinmaxim.financeapp.core.data.local.entity.EntityType
import ru.labinmaxim.financeapp.core.data.local.entity.OpType
import ru.labinmaxim.financeapp.core.data.local.entity.SyncState

/** Stores the local-sync enums as their stable [Enum.name] strings. */
class Converters {

    @TypeConverter
    fun fromSyncState(value: SyncState): String = value.name

    @TypeConverter
    fun toSyncState(value: String): SyncState = SyncState.valueOf(value)

    @TypeConverter
    fun fromEntityType(value: EntityType): String = value.name

    @TypeConverter
    fun toEntityType(value: String): EntityType = EntityType.valueOf(value)

    @TypeConverter
    fun fromOpType(value: OpType): String = value.name

    @TypeConverter
    fun toOpType(value: String): OpType = OpType.valueOf(value)
}
