package com.naveenapps.expensemanager.core.model

/**
 * A period of the date-range filter: its [type] and `[start, end)` in epoch milliseconds. Data
 * only; each platform's UI builds the label (Android: DateRangeText in core:common).
 */
data class DateRangeModel(
    val type: DateRangeType,
    val dateRanges: List<Long>,
)
