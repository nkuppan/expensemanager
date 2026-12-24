package com.naveenapps.expensemanager.feature.analysis

import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

private fun format(date: LocalDate, template: String): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = NSDateFormatter.dateFormatFromTemplate(template, 0uL, NSLocale.currentLocale) ?: template
    val parts = NSDateComponents()
    parts.year = date.year.toLong()
    parts.month = date.monthNumber.toLong()
    parts.day = date.dayOfMonth.toLong()
    return NSCalendar.currentCalendar.dateFromComponents(parts)?.let { formatter.stringFromDate(it) } ?: date.toString()
}

internal actual fun formatMonthAndYear(date: LocalDate): String = format(date, "MMMMyyyy")

internal actual fun formatDayMonth(date: LocalDate, withYear: Boolean): String = format(date, if (withYear) "dMMMyyyy" else "dMMM")
