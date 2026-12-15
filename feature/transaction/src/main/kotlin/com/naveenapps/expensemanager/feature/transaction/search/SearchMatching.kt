package com.naveenapps.expensemanager.feature.transaction.search

/**
 * Shared, case-insensitive "contains" match used by the transaction and recurring lists so both
 * search boxes behave the same. A blank query matches everything.
 */
internal fun matchesSearch(query: String, fields: List<String?>): Boolean {
    val needle = query.trim()
    if (needle.isEmpty()) return true
    return fields.any { it?.contains(needle, ignoreCase = true) == true }
}

/**
 * The ways a user might type an amount: as shown on screen ([formatted], e.g. "₹1,200.50") and as
 * a plain number ([value], e.g. "1200.5"), so both "1,200" and "1200" find it.
 */
internal fun amountSearchFields(value: Double, formatted: String?): List<String?> = listOf(
    formatted,
    value.toBigDecimal().stripTrailingZeros().toPlainString(),
)
