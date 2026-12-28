package com.naveenapps.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.naveenapps.expensemanager.core.model.AccountType

object AccountTypeConverter {

    /**
     * Stored as the ordinal. Until 20 Sep 2023 the enum was CASH, CREDIT_CARD, BANK_ACCOUNT, and
     * the migrations copied the column as it was, so old databases can still hold 2 (a bank
     * account), which crashed the accounts query (IndexOutOfBoundsException: index 2, size 2).
     * 0 (cash) and 1 (credit card) still read as REGULAR and CREDIT; anything else is a regular
     * account. Saving the account writes a current value.
     */
    @ColumnTypeConverter
    fun ordinalToAccountType(value: Int?): AccountType? = value?.let { AccountType.entries.getOrNull(it) ?: AccountType.REGULAR }

    @ColumnTypeConverter
    fun accountTypeToOrdinal(accountType: AccountType?): Int? = accountType?.ordinal
}
