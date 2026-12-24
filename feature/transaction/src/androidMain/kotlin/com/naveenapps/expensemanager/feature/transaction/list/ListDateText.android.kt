package com.naveenapps.expensemanager.feature.transaction.list

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.datetime.LocalDate

// Same patterns and locale as core:common's MonthAndYearFormat ("MMMM yyyy") and DayFormat ("EEEE").
private fun LocalDate.format(pattern: String): String {
    val calendar = Calendar.getInstance().apply {
        clear()
        set(year, monthNumber - 1, dayOfMonth)
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(calendar.time)
}

internal actual fun formatListMonthYear(date: LocalDate): String = date.format("MMMM yyyy")

internal actual fun formatListWeekday(date: LocalDate): String = date.format("EEEE")
