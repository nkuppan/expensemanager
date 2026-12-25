package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant

@Entity(tableName = "budget")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "selected_month")
    val selectedMonth: String,
    /** Optional user-given name (MIGRATION_10_11); NULL shows an automatic name. */
    @ColumnInfo(name = "name", defaultValue = "NULL")
    val name: String? = null,
    @ColumnInfo(name = "amount")
    val amount: Double,
    /** Raw ordinal of `core.model.BudgetPeriod` (0 = MONTHLY, 1 = YEARLY). Defaults to 0 so rows
     * written before this column existed are backfilled as MONTHLY by MIGRATION_5_6. */
    @ColumnInfo(name = "period_type", defaultValue = "0")
    val periodType: Int = 0,
    @ColumnInfo(name = "all_accounts_selected")
    val isAllAccountsSelected: Boolean,
    @ColumnInfo(name = "all_categories_selected")
    val isAllCategoriesSelected: Boolean,
    @ColumnInfo(name = "created_on")
    val createdOn: Instant,
    @ColumnInfo(name = "updated_on")
    val updatedOn: Instant,
    /**
     * Currency the limit ([amount]) is expressed in, fixed at creation. Spending from linked
     * accounts in other currencies is converted into it; the app's display currency never
     * changes what the limit means.
     */
    @ColumnInfo(name = "currency_code")
    val currencyCode: String,
)
