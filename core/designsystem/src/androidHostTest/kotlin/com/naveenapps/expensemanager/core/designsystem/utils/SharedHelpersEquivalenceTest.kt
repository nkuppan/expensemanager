package com.naveenapps.expensemanager.core.designsystem.utils

import androidx.core.graphics.toColorInt
import com.naveenapps.expensemanager.core.common.utils.toColorString
import com.naveenapps.expensemanager.core.common.utils.toExactStartOfTheDayInstant
import com.naveenapps.expensemanager.core.common.utils.toMonth
import com.naveenapps.expensemanager.core.common.utils.toYearInt
import com.naveenapps.expensemanager.core.designsystem.components.colors
import com.naveenapps.expensemanager.core.designsystem.ui.utils.getColorValue
import com.naveenapps.expensemanager.core.foundation.COLOR_BLACK
import com.naveenapps.expensemanager.core.foundation.monthNumberIn
import com.naveenapps.expensemanager.core.foundation.parseColorInt
import com.naveenapps.expensemanager.core.foundation.parseColorIntOr
import com.naveenapps.expensemanager.core.foundation.toArgbHexString
import com.naveenapps.expensemanager.core.foundation.toColorHexString
import com.naveenapps.expensemanager.core.foundation.toStartOfDayInstant
import com.naveenapps.expensemanager.core.foundation.yearIn
import kotlin.time.Duration.Companion.hours
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The shared picker helpers (core:foundation PickerValues.kt) give exactly what the core:common
 * helpers they replace gave (OpenSpec change move-remaining-designsystem-components-to-common,
 * design D3): picked dates land on the same instant and stored colour strings stay byte-identical.
 * Runs under Robolectric because the old colour parsing is android.graphics.Color.
 */
@RunWith(RobolectricTestRunner::class)
class SharedHelpersEquivalenceTest {

    private val originalZone: java.util.TimeZone = java.util.TimeZone.getDefault()

    @After
    fun restoreZone() {
        java.util.TimeZone.setDefault(originalZone)
    }

    private val zones = listOf("UTC", "Asia/Kolkata", "America/Los_Angeles", "Pacific/Kiritimati")

    private fun daysOf(year: Int): List<LocalDate> = generateSequence(LocalDate(year, 1, 1)) { it.plus(DatePeriod(days = 1)) }
        .takeWhile { it.year == year }
        .toList()

    private fun forEachZone(block: (zoneId: String, zone: TimeZone) -> Unit) = zones.forEach { zoneId ->
        // The old helpers read the JVM default zone; the new ones take it as an argument.
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(zoneId))
        block(zoneId, TimeZone.of(zoneId))
    }

    @Test
    fun pickedDaysGiveTheSameInstant() = forEachZone { zoneId, zone ->
        (daysOf(2024) + daysOf(2026)).forEach { day ->
            val pickerMillis = day.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
            assertEquals(
                "$zoneId $day",
                pickerMillis.toExactStartOfTheDayInstant().toEpochMilliseconds(),
                pickerMillis.toStartOfDayInstant(zone).toEpochMilliseconds(),
            )
        }
    }

    @Test
    fun monthAndYearMatchEveryFewHours() = forEachZone { zoneId, zone ->
        (daysOf(2024) + daysOf(2026)).forEach { day ->
            val midnight = day.atStartOfDayIn(TimeZone.UTC)
            listOf(0, 5, 11, 13, 19, 23).forEach { hour ->
                val instant = midnight + hour.hours
                assertEquals("$zoneId $instant month", instant.toMonth(), instant.monthNumberIn(zone))
                assertEquals("$zoneId $instant year", instant.toYearInt(), instant.yearIn(zone))
            }
        }
    }

    @Test
    fun pickerColoursRoundTripAsBefore() {
        colors.forEach { colour ->
            val oldInt = colour.toColorInt()
            assertEquals(colour, oldInt, colour.parseColorInt())
            assertEquals(colour, oldInt.toColorString(), oldInt.toColorHexString())
        }
    }

    @Test
    fun otherStoredColourFormsParseAsBefore() {
        listOf("#d32f2f", "#80D32F2F", "#00000000", "red", "Olive", "LIGHTGREY", "teal").forEach {
            assertEquals(it, it.toColorInt(), it.parseColorInt())
        }
        listOf("#FFF", "#GGGGGG", "orange").forEach {
            assertThrows(it, IllegalArgumentException::class.java) { it.toColorInt() }
            assertThrows(it, IllegalArgumentException::class.java) { it.parseColorInt() }
        }
        // An empty string fails on both, with a different exception: Android reads its first
        // character before checking it (StringIndexOutOfBoundsException); the shared helper says
        // "Unknown color" like the other bad input. Callers only care that it doesn't parse.
        assertThrows(StringIndexOutOfBoundsException::class.java) { "".toColorInt() }
        assertThrows(IllegalArgumentException::class.java) { "".parseColorInt() }
        listOf(0, -1, 0x7F123456, 0xFF.toInt()).forEach {
            assertEquals(it.toString(), it.toColorString(), it.toColorHexString())
        }
    }

    @Test
    fun storedColoursResolveLikeGetColorValue() {
        listOf(null, "", "#D32F2F", "#80D32F2F", "red", "#FFF", "#GGGGGG", "orange").forEach {
            assertEquals(it.toString(), getColorValue(it), it.parseColorIntOr(COLOR_BLACK))
        }
    }

    @Test
    fun argbStringsMatchStringFormat() {
        listOf(0, -1, 0x7F123456, 0xFF6D93FF.toInt(), 0x0000000F, Int.MIN_VALUE).forEach {
            assertEquals(it.toString(), String.format("#%08X", it), it.toArgbHexString())
        }
    }
}
