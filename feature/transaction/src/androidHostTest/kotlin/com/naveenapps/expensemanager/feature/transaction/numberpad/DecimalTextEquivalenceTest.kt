package com.naveenapps.expensemanager.feature.transaction.numberpad

import java.math.BigDecimal
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * iOS turns an amount into the number pad's text with [plainDecimalText]; on the JVM, where Android
 * still uses BigDecimal, it must give the same text for the same number (OpenSpec change
 * make-transaction-form-multiplatform, design D4).
 */
class DecimalTextEquivalenceTest {

    private fun bigDecimal(d: Double) = BigDecimal.valueOf(d).stripTrailingZeros().toPlainString()

    @Test
    fun edgeValuesMatchBigDecimal() {
        listOf(
            0.01, 0.1, 0.1 + 0.2, 1.0, 12.5, 120.0, 999.99, 1.0E7, 1.0E-7, 1.0E15, 1.0E21, 1.0E22,
            123456789.123, 9_999_999_999.99, Double.MIN_VALUE, -12.5, -1.0E7,
        ).forEach { assertEquals(it.toString(), bigDecimal(it), plainDecimalText(it.toString())) }
    }

    @Test
    fun randomAmountsMatchBigDecimal() {
        val random = Random(21)
        repeat(20_000) {
            val cents = random.nextLong(1, 100_000_000_000L)
            val amount = cents / 100.0
            assertEquals(amount.toString(), bigDecimal(amount), plainDecimalText(amount.toString()))
            val any = random.nextDouble(-1.0E12, 1.0E12) * if (random.nextBoolean()) 1.0E-9 else 1.0
            assertEquals(any.toString(), bigDecimal(any), plainDecimalText(any.toString()))
        }
    }
}
