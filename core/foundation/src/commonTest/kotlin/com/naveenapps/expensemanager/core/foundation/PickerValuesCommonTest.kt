package com.naveenapps.expensemanager.core.foundation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

class PickerValuesCommonTest {

    private val kolkata = TimeZone.of("Asia/Kolkata")
    private val losAngeles = TimeZone.of("America/Los_Angeles")

    private fun fixedClock(instant: Instant) = object : Clock {
        override fun now(): Instant = instant
    }

    @Test
    fun pickedDayBecomesLocalMidnight() {
        val utcMidnight = LocalDate(2026, 12, 14).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        assertEquals(LocalDate(2026, 12, 14).atStartOfDayIn(kolkata), utcMidnight.toStartOfDayInstant(kolkata))
        assertEquals(LocalDate(2026, 12, 14).atStartOfDayIn(losAngeles), utcMidnight.toStartOfDayInstant(losAngeles))
    }

    @Test
    fun pickedDayAcrossDaylightSavingStart() {
        val utcMidnight = LocalDate(2026, 3, 8).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        assertEquals(LocalDate(2026, 3, 8).atStartOfDayIn(losAngeles), utcMidnight.toStartOfDayInstant(losAngeles))
    }

    @Test
    fun monthAndYearFollowTheZoneAtNewYear() {
        // 31 Dec 2026 20:00 UTC is already 1 Jan 2027 in Kolkata, still 31 Dec in Los Angeles.
        val instant = Instant.parse("2026-12-31T20:00:00Z")
        assertEquals(1, instant.monthNumberIn(kolkata))
        assertEquals(2027, instant.yearIn(kolkata))
        assertEquals(12, instant.monthNumberIn(losAngeles))
        assertEquals(2026, instant.yearIn(losAngeles))
        assertEquals(1, currentMonthNumber(fixedClock(instant), kolkata))
        assertEquals(2027, currentYear(fixedClock(instant), kolkata))
    }

    @Test
    fun colourStringsAreUpperCaseWithoutAlpha() {
        assertEquals("#D32F2F", 0xFFD32F2F.toInt().toColorHexString())
        assertEquals("#000000", 0xFF000000.toInt().toColorHexString())
        assertEquals("#00796B", 0x8000796B.toInt().toColorHexString())
        assertEquals("#0000FF", 0xFF.toColorHexString())
    }

    @Test
    fun colourStringsParseLikeAndroid() {
        assertEquals(0xFFD32F2F.toInt(), "#D32F2F".parseColorInt())
        assertEquals(0xFFD32F2F.toInt(), "#d32f2f".parseColorInt())
        assertEquals(0x80D32F2F.toInt(), "#80D32F2F".parseColorInt())
        assertEquals(0xFF808000.toInt(), "Olive".parseColorInt())
        assertFailsWith<IllegalArgumentException> { "#FFF".parseColorInt() }
        assertFailsWith<IllegalArgumentException> { "#GGGGGG".parseColorInt() }
        assertFailsWith<IllegalArgumentException> { "".parseColorInt() }
        assertFailsWith<IllegalArgumentException> { "orange".parseColorInt() }
    }

    @Test
    fun colourRoundTrip() {
        listOf("#F44336", "#2196F3", "#009688", "#000000", "#FFFFFF").forEach {
            assertEquals(it, it.parseColorInt().toColorHexString())
        }
    }

    @Test
    fun storedColoursFallBackToTheDefault() {
        assertEquals(0xFFD32F2F.toInt(), "#D32F2F".parseColorIntOr(COLOR_BLACK))
        assertEquals(COLOR_BLACK, null.parseColorIntOr(COLOR_BLACK))
        assertEquals(COLOR_BLACK, "".parseColorIntOr(COLOR_BLACK))
        assertEquals(COLOR_BLACK, "#XYZ".parseColorIntOr(COLOR_BLACK))
        assertEquals(0xFF000000.toInt(), COLOR_BLACK)
    }

    @Test
    fun argbStringsKeepAlpha() {
        assertEquals("#FF6D93FF", 0xFF6D93FF.toInt().toArgbHexString())
        assertEquals("#00000000", 0.toArgbHexString())
        assertEquals("#0000000F", 0xF.toArgbHexString())
        assertEquals(0x806D93FF.toInt(), 0x806D93FF.toInt().toArgbHexString().parseColorInt())
    }
}
