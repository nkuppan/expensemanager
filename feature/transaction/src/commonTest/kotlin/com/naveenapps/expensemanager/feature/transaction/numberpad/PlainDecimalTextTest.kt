package com.naveenapps.expensemanager.feature.transaction.numberpad

import kotlin.test.Test
import kotlin.test.assertEquals

/** The number pad's starting text on every platform (OpenSpec change make-transaction-form-multiplatform, D4). */
class PlainDecimalTextTest {

    @Test
    fun amountsBecomePlainTextWithoutTrailingZeros() {
        assertEquals("120", 120.0.toPlainDecimalString())
        assertEquals("12.5", 12.50.toPlainDecimalString())
        assertEquals("0.01", 0.01.toPlainDecimalString())
        assertEquals("10000000", 1.0E7.toPlainDecimalString())
        assertEquals("1234567.89", 1234567.89.toPlainDecimalString())
        assertEquals("0.00001", 1.0E-5.toPlainDecimalString())
        assertEquals("100", 100.0.toPlainDecimalString())
    }

    @Test
    fun shortestTextFormsConvert() {
        assertEquals("120", plainDecimalText("120.0"))
        assertEquals("10000000", plainDecimalText("1.0E7"))
        assertEquals("12345000000000000000000", plainDecimalText("1.2345E22"))
        assertEquals("0.00012", plainDecimalText("1.2E-4"))
        assertEquals("-0.5", plainDecimalText("-0.5"))
        assertEquals("0", plainDecimalText("0.0"))
        assertEquals("0.30000000000000004", plainDecimalText("0.30000000000000004"))
    }
}
