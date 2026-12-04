package com.naveenapps.expensemanager.core.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AmountRangeTest {

    @Test
    fun noBoundsMatchesEverything() {
        assertFalse(AmountRange.NONE.isActive)
        assertTrue(0L in AmountRange.NONE)
        assertTrue(9_999_999_000L in AmountRange.NONE)
    }

    @Test
    fun onlyAMinimumMatchesThatAmountAndMore() {
        val range = AmountRange(minMilli = 100_000L)
        assertTrue(range.isActive)
        assertFalse(99_999L in range)
        assertTrue(100_000L in range)
        assertTrue(5_000_000L in range)
    }

    @Test
    fun onlyAMaximumMatchesThatAmountAndLess() {
        val range = AmountRange(maxMilli = 500_000L)
        assertTrue(0L in range)
        assertTrue(500_000L in range)
        assertFalse(500_001L in range)
    }

    @Test
    fun bothBoundsMatchInsideTheRangeInclusive() {
        val range = AmountRange(minMilli = 100_000L, maxMilli = 500_000L)
        assertFalse(99_999L in range)
        assertTrue(100_000L in range)
        assertTrue(250_500L in range)
        assertTrue(500_000L in range)
        assertFalse(500_001L in range)
    }

    @Test
    fun theSignIsIgnored() {
        assertTrue(-250_000L in AmountRange(minMilli = 100_000L, maxMilli = 500_000L))
    }

    @Test
    fun aMinimumAboveTheMaximumIsInvalid() {
        assertFalse(AmountRange(minMilli = 500_000L, maxMilli = 100_000L).isValid)
        assertTrue(AmountRange(minMilli = 100_000L, maxMilli = 100_000L).isValid)
        assertTrue(AmountRange(minMilli = 100_000L).isValid)
    }
}
