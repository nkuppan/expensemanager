package com.naveenapps.expensemanager.feature.dashboard

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterPercentStyle
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970

private fun dateFormatter(template: String): NSDateFormatter = NSDateFormatter().apply {
    dateFormat = NSDateFormatter.dateFormatFromTemplate(template, 0uL, NSLocale.currentLocale) ?: template
}

internal actual fun formatMonthYear(month: Instant): String {
    val date = NSDate.dateWithTimeIntervalSince1970(month.toEpochMilliseconds() / 1000.0)
    return dateFormatter("MMMMyyyy").stringFromDate(date)
}

internal actual fun formatShortMonth(date: LocalDate): String {
    val parts = NSDateComponents()
    parts.year = date.year.toLong()
    parts.month = date.monthNumber.toLong()
    parts.day = date.dayOfMonth.toLong()
    return NSCalendar.currentCalendar.dateFromComponents(parts)?.let { dateFormatter("MMM").stringFromDate(it) }
        ?: date.toString()
}

internal actual fun formatPercent(fraction: Double): String {
    val formatter = NSNumberFormatter().apply { numberStyle = NSNumberFormatterPercentStyle }
    return formatter.stringFromNumber(NSNumber(fraction)) ?: "${(fraction * 100).toInt()}%"
}
