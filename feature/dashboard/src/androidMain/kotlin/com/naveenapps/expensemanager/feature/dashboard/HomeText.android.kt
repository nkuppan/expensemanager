package com.naveenapps.expensemanager.feature.dashboard

import android.text.format.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate

internal actual fun formatMonthYear(month: Instant): String {
    val locale = Locale.getDefault()
    return SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "MMMMyyyy"), locale)
        .format(month.toEpochMilliseconds())
}

internal actual fun formatShortMonth(date: LocalDate): String = date.toJavaLocalDate().format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault()))

internal actual fun formatPercent(fraction: Double): String = NumberFormat.getPercentInstance().format(fraction)
