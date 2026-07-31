package ru.labinmaxim.financeapp.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Reference data pulled from the server; never mutated locally. */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val emoji: String,
    val isIncome: Boolean,
)
