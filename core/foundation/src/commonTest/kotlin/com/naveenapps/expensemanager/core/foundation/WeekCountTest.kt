package com.naveenapps.expensemanager.core.foundation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

class WeekCountTest {

    private val us = WeekRules(DayOfWeek.SUNDAY, 1)
    private val iso = WeekRules(DayOfWeek.MONDAY, 4)

    @Test
    fun weeksInAMonth() {
        // December 2026 starts on a Tuesday: Sun 29 Nov – Sat 5 Dec is week 1, then four more.
        assertEquals(5, weeksInMonth(LocalDate(2026, 12, 9), us))
        assertEquals(5, weeksInMonth(LocalDate(2026, 12, 9), iso))
        // February 2026 starts on a Sunday and has exactly four Sunday-to-Saturday weeks.
        assertEquals(4, weeksInMonth(LocalDate(2026, 2, 1), us))
        assertEquals(4, weeksInMonth(LocalDate(2026, 2, 28), iso))
        // August 2026 starts on a Saturday: a one-day first week still counts with Sunday/1.
        assertEquals(6, weeksInMonth(LocalDate(2026, 8, 15), us))
    }

    @Test
    fun weeksInAYear() {
        // 2026 starts on a Thursday: 53 ISO weeks, 52 US weeks.
        assertEquals(52, weeksInYear(2026, us))
        assertEquals(53, weeksInYear(2026, iso))
        // 2020 is a leap year starting on a Wednesday: 53 ISO weeks.
        assertEquals(53, weeksInYear(2020, iso))
        // 2022 starts on a Saturday: a one-day week 1 and 53 US weeks.
        assertEquals(53, weeksInYear(2022, us))
        assertEquals(52, weeksInYear(2025, iso))
    }
}
