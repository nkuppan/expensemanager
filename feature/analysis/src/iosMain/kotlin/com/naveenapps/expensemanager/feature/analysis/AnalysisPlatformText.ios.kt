package com.naveenapps.expensemanager.feature.analysis

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.currentLocale

private val SUFFIXES = charArrayOf(' ', 'k', 'M', 'B', 'T', 'P', 'E')

// The same rule as core:common's getCompactNumber: one decimal and a suffix from thousands up,
// otherwise the whole number with grouping.
internal actual fun formatCompactNumber(value: Double): String {
    val whole = value.toLong()
    val magnitude = floor(log10(whole.toDouble())).toInt()
    val base = magnitude / 3
    val formatter = NSNumberFormatter().apply { numberStyle = NSNumberFormatterDecimalStyle }
    return if (magnitude >= 3 && base < SUFFIXES.size) {
        formatter.minimumFractionDigits = 1uL
        formatter.maximumFractionDigits = 1uL
        formatter.usesGroupingSeparator = false
        (formatter.stringFromNumber(NSNumber(whole / 10.0.pow(base * 3))) ?: "") + SUFFIXES[base]
    } else {
        formatter.maximumFractionDigits = 0uL
        formatter.stringFromNumber(NSNumber(whole.toDouble())) ?: whole.toString()
    }
}

private fun symbols(short: Boolean): List<String> {
    val formatter = NSDateFormatter().apply { locale = NSLocale.currentLocale }
    @Suppress("UNCHECKED_CAST")
    return (if (short) formatter.shortWeekdaySymbols else formatter.weekdaySymbols) as List<String>
}

// NSDateFormatter's symbols start on Sunday; isoDayNumber is Monday 1 … Sunday 7.
internal actual fun DayOfWeek.fullName(): String = symbols(short = false)[isoDayNumber % 7]
    .replaceFirstChar { it.titlecase() }

internal actual fun DayOfWeek.shortName(): String = symbols(short = true)[isoDayNumber % 7]
