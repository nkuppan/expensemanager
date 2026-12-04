package com.naveenapps.expensemanager.core.model

import kotlin.math.absoluteValue

/**
 * The transaction list's amount filter, in milli-units (₹20.50 = 20500). Both bounds are
 * inclusive and either can be missing: only a minimum shows that amount and more, only a maximum
 * shows that amount and less, neither shows everything.
 */
data class AmountRange(
    val minMilli: Long? = null,
    val maxMilli: Long? = null,
) {
    /** True when at least one bound is set. */
    val isActive: Boolean get() = minMilli != null || maxMilli != null

    /** False when the minimum is above the maximum, which nothing can match. */
    val isValid: Boolean get() = minMilli == null || maxMilli == null || minMilli <= maxMilli

    /** Whether an amount (in milli-units) is inside the range. The sign is ignored. */
    operator fun contains(amountMilli: Long): Boolean {
        val value = amountMilli.absoluteValue
        return (minMilli == null || value >= minMilli) && (maxMilli == null || value <= maxMilli)
    }

    companion object {
        /** No bounds: everything matches. */
        val NONE = AmountRange()
    }
}
