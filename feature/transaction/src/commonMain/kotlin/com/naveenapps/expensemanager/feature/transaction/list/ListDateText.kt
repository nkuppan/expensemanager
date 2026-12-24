package com.naveenapps.expensemanager.feature.transaction.list

import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import kotlin.time.Clock
import kotlinx.datetime.LocalDate

/** A day key ("30/11/2026") as a date; today when it isn't one (as core:common's fromCompleteDate). */
internal fun String.dayKeyToLocalDate(): LocalDate {
    val parts = split("/").mapNotNull { it.toIntOrNull() }
    return parts.takeIf { it.size == 3 }
        ?.let { (day, month, year) -> runCatching { LocalDate(year, month, day) }.getOrNull() }
        ?: Clock.System.now().toLocalDateIn()
}

/** "November 2026" in the app's language (the day header's month). */
internal expect fun formatListMonthYear(date: LocalDate): String

/** "Monday" in the app's language (the day header's weekday). */
internal expect fun formatListWeekday(date: LocalDate): String
