package com.naveenapps.expensemanager.core.settings.display

import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * The display formats give the same text on the JVM (Android's SimpleDateFormat) and the iOS
 * simulator (NSDateFormatter) (OpenSpec change make-date-time-display-text-multiplatform). English
 * and UTC are fixed through formatDateTime's arguments, so the result doesn't depend on the
 * machine's language or zone; the app itself passes the current language and the device zone.
 */
class DateTimeDisplayContractTest {

    private val afternoon = Instant.parse("2026-11-30T14:05:00Z").toEpochMilliseconds()
    private val morning = Instant.parse("2026-03-05T09:07:00Z").toEpochMilliseconds()

    private fun english(epochMillis: Long, pattern: String) = formatDateTime(epochMillis, pattern, WESTERN_DIGITS, "UTC")

    @AfterTest
    fun resetFormats() {
        DateTimeDisplaySettings.set(DateTimeFormat())
    }

    @Test
    fun everyDateFormat() {
        val expected = mapOf(
            DateFormatType.DAY_MONTH_YEAR_SLASH to listOf("30/11/2026", "05/03/2026"),
            DateFormatType.MONTH_DAY_YEAR_SLASH to listOf("11/30/2026", "03/05/2026"),
            DateFormatType.YEAR_MONTH_DAY_DASH to listOf("2026-11-30", "2026-03-05"),
            DateFormatType.DAY_MONTH_YEAR_DOT to listOf("30.11.2026", "05.03.2026"),
            DateFormatType.DAY_SHORT_MONTH_YEAR to listOf("30 Nov 2026", "5 Mar 2026"),
            DateFormatType.SHORT_MONTH_DAY_YEAR to listOf("Nov 30, 2026", "Mar 5, 2026"),
            DateFormatType.LONG_MONTH_DAY_YEAR to listOf("November 30, 2026", "March 05, 2026"),
        )
        assertEquals(DateFormatType.entries.toSet(), expected.keys)
        expected.forEach { (format, texts) ->
            assertEquals(texts[0], english(afternoon, format.pattern), format.name)
            assertEquals(texts[1], english(morning, format.pattern), format.name)
        }
    }

    @Test
    fun bothTimeFormats() {
        assertEquals("02:05 PM", english(afternoon, TimeFormatType.TWELVE_HOUR.pattern!!))
        assertEquals("09:07 AM", english(morning, TimeFormatType.TWELVE_HOUR.pattern!!))
        assertEquals("14:05", english(afternoon, TimeFormatType.TWENTY_FOUR_HOUR.pattern!!))
        assertEquals("09:07", english(morning, TimeFormatType.TWENTY_FOUR_HOUR.pattern!!))
    }

    @Test
    fun numericDatesUseWesternDigitsAndTheGivenZone() {
        // 30 Nov 20:00 UTC is already 1 Dec in Kolkata (UTC+5:30).
        val evening = Instant.parse("2026-11-30T20:00:00Z").toEpochMilliseconds()
        assertEquals("01/12/2026", formatDateTime(evening, DateFormatType.DAY_MONTH_YEAR_SLASH.pattern, WESTERN_DIGITS, "Asia/Kolkata"))
        assertEquals("30/11/2026", formatDateTime(evening, DateFormatType.DAY_MONTH_YEAR_SLASH.pattern, WESTERN_DIGITS, "UTC"))
    }

    @Test
    fun aStringThatIsNotADayKeyIsShownAsItIs() {
        assertEquals("Yesterday", "Yesterday".dayKeyToDisplayDate())
        assertEquals("31/02/2026", "31/02/2026".dayKeyToDisplayDate())
    }

    @Test
    fun timeOfDayInTwentyFourHours() {
        assertEquals("14:05", displayTimeOf(14, 5, TimeFormatType.TWENTY_FOUR_HOUR))
        assertEquals("00:00", displayTimeOf(0, 0, TimeFormatType.TWENTY_FOUR_HOUR))
    }

    @Test
    fun systemTimeFormatFollowsTheDevice() {
        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.SYSTEM), systemIs24Hour = false)
        assertFalse(isDisplay24Hour())
        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.SYSTEM), systemIs24Hour = true)
        assertTrue(isDisplay24Hour())
        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.TWELVE_HOUR), systemIs24Hour = true)
        assertFalse(isDisplay24Hour())
        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.TWENTY_FOUR_HOUR), systemIs24Hour = false)
        assertTrue(isDisplay24Hour())
    }
}
