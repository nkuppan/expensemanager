package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant

/** A label for transactions. Linked to them through [TransactionTagEntity]. */
@Entity(tableName = "tag")
data class TagEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "created_on")
    val createdOn: Instant,
    @ColumnInfo(name = "updated_on")
    val updatedOn: Instant,
)
