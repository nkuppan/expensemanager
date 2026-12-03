package com.naveenapps.expensemanager.core.foundation

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number

/**
 * How a platform counts weeks: the first day of the week and how many days of a month or year the
 * first week needs (Android `java.util.Calendar`, iOS `NSCalendar`; they follow the user's region).
 */
data class WeekRules(val firstDayOfWeek: DayOfWeek, val minimalDaysInFirstWeek: Int) {
    init {
        require(minimalDaysInFirstWeek in 1..7) { "minimalDaysInFirstWeek must be 1..7" }
    }
}

/**
 * Weeks in the month of [date] under [rules]: what `GregorianCalendar.getActualMaximum(WEEK_OF_MONTH)`
 * returns (its algorithm, ported; OpenSpec change add-ios-platform-repositories, design D2).
 */
fun weeksInMonth(date: LocalDate, rules: WeekRules): Int {
    val first = LocalDate(date.year, date.month, 1)
    var monthLength = daysInMonth(date.year, date.month.number)
    val daysInFirstWeek = 7 - daysAfterWeekStart(first.dayOfWeek, rules)
    var weeks = 3
    if (daysInFirstWeek >= rules.minimalDaysInFirstWeek) weeks++
    monthLength -= daysInFirstWeek + 7 * 3
    if (monthLength > 0) {
        weeks++
        if (monthLength > 7) weeks++
    }
    return weeks
}

/** Weeks in [year] under [rules]: what `GregorianCalendar.getActualMaximum(WEEK_OF_YEAR)` returns. */
fun weeksInYear(year: Int, rules: WeekRules): Int {
    val dayOfWeek = daysAfterWeekStart(LocalDate(year, 1, 1).dayOfWeek, rules)
    val magic = dayOfWeek + rules.minimalDaysInFirstWeek - 1
    return if (magic == 6 || (isLeapYear(year) && (magic == 5 || magic == 12))) 53 else 52
}

/** 0 when [day] is the first day of the week, up to 6. */
private fun daysAfterWeekStart(day: DayOfWeek, rules: WeekRules): Int = (day.isoDayNumber - rules.firstDayOfWeek.isoDayNumber + 7) % 7

private fun isLeapYear(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (isLeapYear(year)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}
