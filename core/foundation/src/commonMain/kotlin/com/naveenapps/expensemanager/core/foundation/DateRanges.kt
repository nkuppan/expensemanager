package com.naveenapps.expensemanager.core.foundation

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

// The periods of the date-range filter, as `[start, end)` in epoch milliseconds: each period
// starts at midnight in [timeZone] (moved from core:common; OpenSpec change
// make-date-range-filter-multiplatform).

fun getTodayRange(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    now: Instant = Clock.System.now(),
): List<Long> {
    val today = now.toLocalDateTime(timeZone).date
    return range(today, today.plus(1, DateTimeUnit.DAY), timeZone)
}

/**
 * Sunday to Saturday: the week starts on the most recent Sunday, today when it's Sunday (design D3;
 * before 1.4.35 a Sunday went back 7 days and showed the previous week).
 */
fun getThisWeekRange(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    now: Instant = Clock.System.now(),
): List<Long> {
    val today = now.toLocalDateTime(timeZone).date
    val sunday = today.minus(today.dayOfWeek.isoDayNumber % 7, DateTimeUnit.DAY)
    return range(sunday, sunday.plus(1, DateTimeUnit.WEEK), timeZone)
}

fun getThisMonthRange(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    now: Instant = Clock.System.now(),
): List<Long> {
    val today = now.toLocalDateTime(timeZone).date
    val first = LocalDate(today.year, today.month, 1)
    return range(first, first.plus(1, DateTimeUnit.MONTH), timeZone)
}

fun getThisYearRange(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    now: Instant = Clock.System.now(),
): List<Long> {
    val today = now.toLocalDateTime(timeZone).date
    val first = LocalDate(today.year, 1, 1)
    return range(first, first.plus(1, DateTimeUnit.YEAR), timeZone)
}

private fun range(start: LocalDate, end: LocalDate, timeZone: TimeZone): List<Long> = listOf(
    start.atStartOfDayIn(timeZone).toEpochMilliseconds(),
    end.atStartOfDayIn(timeZone).toEpochMilliseconds(),
)
