package com.naveenapps.expensemanager.feature.budget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.currentLocale

private fun formatterFor(template: String): (LocalDate) -> String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = NSDateFormatter.dateFormatFromTemplate(template, 0uL, NSLocale.currentLocale) ?: template
    return { date ->
        val parts = NSDateComponents()
        parts.year = date.year.toLong()
        parts.month = date.monthNumber.toLong()
        parts.day = date.dayOfMonth.toLong()
        NSCalendar.currentCalendar.dateFromComponents(parts)?.let { formatter.stringFromDate(it) } ?: date.toString()
    }
}

@Composable
internal actual fun rememberMonthYearFormatter(): (LocalDate) -> String = remember { formatterFor("MMMMyyyy") }

@Composable
internal actual fun rememberMonthNameFormatter(): (LocalDate) -> String = remember { formatterFor("LLLL") }

internal actual fun Float.toPercentLabel(): String {
    val formatter = NSNumberFormatter()
    formatter.numberStyle = NSNumberFormatterDecimalStyle
    formatter.minimumFractionDigits = 2uL
    formatter.maximumFractionDigits = 2uL
    return (formatter.stringFromNumber(NSNumber(this)) ?: toString()) + " %"
}
