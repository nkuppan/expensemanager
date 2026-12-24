package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Instant

@Entity(
    tableName = "budget_account_relation",
    foreignKeys = [
        ForeignKey(
            entity = BudgetEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("budget_id"),
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("account_id"),
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    // One index per foreign-key column, for the cascades and the lookups by budget (schema 13,
    // OpenSpec change add-budget-relation-indexes).
    indices = [
        Index(value = ["budget_id"]),
        Index(value = ["account_id"]),
    ],
)
data class BudgetAccountEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "budget_id")
    val budgetId: String,
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "created_on")
    val createdOn: Instant,
    @ColumnInfo(name = "updated_on")
    val updatedOn: Instant,
)
