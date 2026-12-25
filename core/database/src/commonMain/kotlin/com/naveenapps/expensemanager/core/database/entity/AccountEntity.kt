package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.naveenapps.expensemanager.core.model.AccountType
import kotlin.time.Instant

@Entity(tableName = "account")
data class AccountEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "type")
    val type: AccountType,
    @ColumnInfo(name = "icon_background_color")
    val iconBackgroundColor: String,
    @ColumnInfo(name = "icon_name")
    val iconName: String,
    @ColumnInfo(name = "amount")
    val amount: Double,
    @ColumnInfo(name = "credit_limit")
    val creditLimit: Double,
    @ColumnInfo(name = "sequence")
    val sequence: Int,
    @ColumnInfo(name = "created_on")
    val createdOn: Instant,
    @ColumnInfo(name = "updated_on")
    val updatedOn: Instant,
    @ColumnInfo(name = "custom_image_path", defaultValue = "NULL")
    val customImagePath: String? = null,
    /** ISO 4217 code, fixed at creation: an account's currency can never change. */
    @ColumnInfo(name = "currency_code")
    val currencyCode: String,
    /** Archived accounts are hidden from lists/pickers but kept so their history stays intact. */
    @ColumnInfo(name = "is_archived", defaultValue = "0")
    val isArchived: Boolean = false,
)
