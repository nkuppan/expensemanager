package com.naveenapps.expensemanager.core.database.utils

import com.naveenapps.expensemanager.core.model.AccountType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AccountTypeConverterTest {

    @Test
    fun currentValuesRoundTrip() {
        AccountType.entries.forEach { type ->
            assertEquals(type, AccountTypeConverter.ordinalToAccountType(AccountTypeConverter.accountTypeToOrdinal(type)))
        }
    }

    @Test
    fun theStoredValuesKeepTheirMeaning() {
        assertEquals(AccountType.REGULAR, AccountTypeConverter.ordinalToAccountType(0))
        assertEquals(AccountType.CREDIT, AccountTypeConverter.ordinalToAccountType(1))
    }

    @Test
    fun aBankAccountFromBefore20Sep2023IsARegularAccount() {
        // The enum was CASH, CREDIT_CARD, BANK_ACCOUNT then: 2 crashed the accounts query.
        assertEquals(AccountType.REGULAR, AccountTypeConverter.ordinalToAccountType(2))
    }

    @Test
    fun anyOtherUnknownValueIsARegularAccount() {
        assertEquals(AccountType.REGULAR, AccountTypeConverter.ordinalToAccountType(7))
        assertEquals(AccountType.REGULAR, AccountTypeConverter.ordinalToAccountType(-1))
    }

    @Test
    fun nullStaysNull() {
        assertNull(AccountTypeConverter.ordinalToAccountType(null))
    }
}
