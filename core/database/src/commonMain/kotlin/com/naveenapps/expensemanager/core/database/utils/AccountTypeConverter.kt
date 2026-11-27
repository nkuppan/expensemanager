package com.naveenapps.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.naveenapps.expensemanager.core.model.AccountType

object AccountTypeConverter {

    @ColumnTypeConverter
    fun ordinalToAccountType(value: Int?): AccountType? = value?.let { AccountType.entries[value] }

    @ColumnTypeConverter
    fun accountTypeToOrdinal(accountType: AccountType?): Int? = accountType?.ordinal
}
