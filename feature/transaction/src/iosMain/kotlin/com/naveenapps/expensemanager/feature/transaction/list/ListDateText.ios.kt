package com.naveenapps.expensemanager.feature.transaction.list

import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

private fun LocalDate.format(pattern: String): String {
    val parts = NSDateComponents()
    parts.year = year.toLong()
    parts.month = monthNumber.toLong()
    parts.day = dayOfMonth.toLong()
    val formatter = NSDateFormatter().apply {
        locale = NSLocale.currentLocale
        dateFormat = pattern
    }
    return NSCalendar.currentCalendar.dateFromComponents(parts)?.let { formatter.stringFromDate(it) } ?: toString()
}

internal actual fun formatListMonthYear(date: LocalDate): String = date.format("MMMM yyyy")

internal actual fun formatListWeekday(date: LocalDate): String = date.format("EEEE")
