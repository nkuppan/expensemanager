package com.naveenapps.expensemanager.core.common.utils

import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import java.util.Date
import java.util.Locale
import java.util.TimeZone as JavaTimeZone
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DateTimeDisplayTest {

    private val originalZone = JavaTimeZone.getDefault()
    private val originalLocale = Locale.getDefault()

    // 30 Nov 2026, 14:05 local time.
    private val instant: Instant = LocalDateTime(2026, 11, 30, 14, 5).toInstant(TimeZone.of("Asia/Kolkata"))

    @Before
    fun setUp() {
        JavaTimeZone.setDefault(JavaTimeZone.getTimeZone("Asia/Kolkata"))
        Locale.setDefault(Locale.US)
        DateTimeDisplaySettings.set(DateTimeFormat())
    }

    @After
    fun tearDown() {
        JavaTimeZone.setDefault(originalZone)
        Locale.setDefault(originalLocale)
        DateTimeDisplaySettings.set(DateTimeFormat())
    }

    @Test
    fun everyDateFormat() {
        val expected = mapOf(
            DateFormatType.DAY_MONTH_YEAR_SLASH to "30/11/2026",
            DateFormatType.MONTH_DAY_YEAR_SLASH to "11/30/2026",
            DateFormatType.YEAR_MONTH_DAY_DASH to "2026-11-30",
            DateFormatType.DAY_MONTH_YEAR_DOT to "30.11.2026",
            DateFormatType.DAY_SHORT_MONTH_YEAR to "30 Nov 2026",
            DateFormatType.SHORT_MONTH_DAY_YEAR to "Nov 30, 2026",
            DateFormatType.LONG_MONTH_DAY_YEAR to "November 30, 2026",
        )
        assertEquals(DateFormatType.entries.toSet(), expected.keys)
        expected.forEach { (format, text) -> assertEquals(format.name, text, instant.toDisplayDate(format)) }
    }

    @Test
    fun followsTheSavedChoice() {
        DateTimeDisplaySettings.set(DateTimeFormat(date = DateFormatType.YEAR_MONTH_DAY_DASH))

        assertEquals("2026-11-30", instant.toDisplayDate())
        assertEquals("2026-11-30", "30/11/2026".dayKeyToDisplayDate())
        assertEquals("2026-11-30", LocalDate(2026, 11, 30).toDisplayDate())
    }

    // The defaults give exactly what the screens and exports showed before the setting existed.
    @Test
    fun originalFormatsAreUnchanged() {
        val date = Date(instant.toEpochMilliseconds())
        assertEquals(date.toCompleteDateWithDate(), instant.toDisplayDate(DateFormatType.DAY_MONTH_YEAR_SLASH))
        assertEquals(date.toCompleteDate(), instant.toDisplayDate(DateFormatType.LONG_MONTH_DAY_YEAR))
        assertEquals(date.toTimeAndMinutes(), instant.toDisplayTime(TimeFormatType.TWENTY_FOUR_HOUR))
        assertEquals(date.toTimeAndMinutesWithAMPM(), instant.toDisplayTime(TimeFormatType.TWELVE_HOUR))
    }

    @Test
    fun monthNamesFollowTheLanguageButNumericDatesKeepWesternDigits() {
        Locale.setDefault(Locale.forLanguageTag("ar"))

        assertEquals("30/11/2026", instant.toDisplayDate(DateFormatType.DAY_MONTH_YEAR_SLASH))
        assertEquals(Date(instant.toEpochMilliseconds()).toCompleteDate(), instant.toDisplayDate(DateFormatType.LONG_MONTH_DAY_YEAR))
    }

    @Test
    fun timeFormats() {
        assertEquals("14:05", instant.toDisplayTime(TimeFormatType.TWENTY_FOUR_HOUR))
        assertEquals("02:05 PM", instant.toDisplayTime(TimeFormatType.TWELVE_HOUR))
        assertEquals("07:30", displayTimeOf(7, 30, TimeFormatType.TWENTY_FOUR_HOUR))
        assertEquals("07:30 PM", displayTimeOf(19, 30, TimeFormatType.TWELVE_HOUR))
    }

    @Test
    fun systemTimeFollowsThePhone() {
        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.SYSTEM), systemIs24Hour = false)
        assertEquals("02:05 PM", instant.toDisplayTime())

        DateTimeDisplaySettings.set(DateTimeFormat(time = TimeFormatType.SYSTEM), systemIs24Hour = true)
        assertEquals("14:05", instant.toDisplayTime())
    }

    @Test
    fun somethingThatIsNotADayKeyIsShownAsItIs() {
        assertEquals("Today", "Today".dayKeyToDisplayDate())
        assertEquals("31/02/2026", "31/02/2026".dayKeyToDisplayDate())
    }

    @Test
    fun timesAreTwelveHourUntilTheUserChooses() {
        DateTimeDisplaySettings.set(DateTimeFormat(), systemIs24Hour = true)

        assertEquals("02:05 PM", instant.toDisplayTime())
        assertEquals(false, isDisplay24Hour())
    }
}
