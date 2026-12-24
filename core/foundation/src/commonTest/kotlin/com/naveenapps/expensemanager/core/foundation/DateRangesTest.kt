package com.naveenapps.expensemanager.core.foundation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant

class DateRangesTest {

    private fun startOf(date: LocalDate, zone: TimeZone): Long = date.atStartOfDayIn(zone).toEpochMilliseconds()

    @Test
    fun theWeekRunsFromSundayToSaturdayOnEveryDay() {
        listOf(TimeZone.UTC, TimeZone.of("America/New_York"), TimeZone.of("Asia/Kolkata")).forEach { zone ->
            (6..12).forEach { day ->
                val now = LocalDateTime(2026, 12, day, 10, 0).toInstant(zone)
                assertEquals(
                    listOf(startOf(LocalDate(2026, 12, 6), zone), startOf(LocalDate(2026, 12, 13), zone)),
                    getThisWeekRange(zone, now),
                    "Dec $day in $zone",
                )
            }
        }
    }

    @Test
    fun aSundayStartsItsOwnWeek() {
        val zone = TimeZone.UTC
        val sunday = LocalDateTime(2026, 12, 13, 0, 0).toInstant(zone)
        val lateSunday = LocalDateTime(2026, 12, 13, 23, 59).toInstant(zone)

        val expected = listOf(startOf(LocalDate(2026, 12, 13), zone), startOf(LocalDate(2026, 12, 20), zone))
        assertEquals(expected, getThisWeekRange(zone, sunday))
        assertEquals(expected, getThisWeekRange(zone, lateSunday))
    }

    @Test
    fun aWeekAcrossTheDaylightSavingChangeStartsAndEndsAtMidnight() {
        val zone = TimeZone.of("America/New_York")
        val range = getThisWeekRange(zone, LocalDateTime(2026, 3, 8, 12, 0).toInstant(zone))

        assertEquals(listOf(startOf(LocalDate(2026, 3, 8), zone), startOf(LocalDate(2026, 3, 15), zone)), range)
        // 7 days minus the hour the clocks went forward.
        assertEquals(7L * 24 * 60 * 60 * 1000 - 60 * 60 * 1000, range[1] - range[0])
    }

    @Test
    fun todayMonthAndYear() {
        val zone = TimeZone.of("Asia/Kolkata")
        val now = LocalDateTime(2026, 12, 9, 10, 0).toInstant(zone)

        assertEquals(listOf(startOf(LocalDate(2026, 12, 9), zone), startOf(LocalDate(2026, 12, 10), zone)), getTodayRange(zone, now))
        assertEquals(listOf(startOf(LocalDate(2026, 12, 1), zone), startOf(LocalDate(2027, 1, 1), zone)), getThisMonthRange(zone, now))
        assertEquals(listOf(startOf(LocalDate(2026, 1, 1), zone), startOf(LocalDate(2027, 1, 1), zone)), getThisYearRange(zone, now))
    }

    @Test
    fun theLastMinuteOfTheYearIsStillThatYear() {
        val zone = TimeZone.UTC
        val now = LocalDateTime(2026, 12, 31, 23, 59).toInstant(zone)

        assertEquals(listOf(startOf(LocalDate(2026, 12, 1), zone), startOf(LocalDate(2027, 1, 1), zone)), getThisMonthRange(zone, now))
        assertEquals(listOf(startOf(LocalDate(2026, 1, 1), zone), startOf(LocalDate(2027, 1, 1), zone)), getThisYearRange(zone, now))
    }
}
