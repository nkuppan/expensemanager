package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.foundation.WeekRules
import com.naveenapps.expensemanager.core.foundation.weeksInMonth
import com.naveenapps.expensemanager.core.foundation.weeksInYear
import com.naveenapps.expensemanager.core.repository.CalendarWeeksRepository
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Weeks in the month and year of an instant, in the device's zone, under the platform's week rules
 * (Android: `Calendar.getInstance()`, iOS: `NSCalendar.currentCalendar`), both read on every call
 * as `Calendar.getInstance()` was (OpenSpec change add-ios-platform-repositories, design D2).
 */
class CalendarWeeksRepositoryImpl(
    private val rules: () -> WeekRules,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : CalendarWeeksRepository {

    override fun weeksInMonthOf(at: Instant): Int = weeksInMonth(at.toLocalDateTime(timeZone()).date, rules())

    override fun weeksInYearOf(at: Instant): Int = weeksInYear(at.toLocalDateTime(timeZone()).date.year, rules())
}
