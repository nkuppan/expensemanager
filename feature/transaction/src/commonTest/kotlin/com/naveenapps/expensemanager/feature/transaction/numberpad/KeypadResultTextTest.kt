package com.naveenapps.expensemanager.feature.transaction.numberpad

import kotlin.test.Test
import kotlin.test.assertEquals

/** The keypad shows "₹640" for a whole amount, as on the board (match-transaction-form-to-board). */
class KeypadResultTextTest {

    @Test
    fun wholeAmountsDropTheirZeroCents() {
        assertEquals("640", "640.00".withoutZeroCents())
        assertEquals("640", "640,00".withoutZeroCents())
        assertEquals("12.50", "12.50".withoutZeroCents())
        assertEquals("1000", "1000.00".withoutZeroCents())
        assertEquals("0", "0".withoutZeroCents())
    }
}
