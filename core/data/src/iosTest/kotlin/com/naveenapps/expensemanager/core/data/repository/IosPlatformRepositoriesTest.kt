package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.foundation.WeekRules
import com.naveenapps.expensemanager.core.foundation.weeksInMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitWeekOfMonth
import platform.Foundation.NSDate
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeZoneWithName

/** The repositories iOS implements itself (OpenSpec change add-ios-platform-repositories). */
@OptIn(ExperimentalForeignApi::class)
class IosPlatformRepositoriesTest {

    @Test
    fun deviceDetailsAreFilled() {
        val device = IosDevicePropertyRepository()

        assertTrue(device.getDeviceName().isNotBlank())
        assertEquals("Apple", device.getDeviceBrandName())
        assertTrue(device.getDeviceOsVersion().matches(Regex("""\d+\.\d+\.\d+""")), device.getDeviceOsVersion())
        device.getRegionCountryCodes().forEach { guess ->
            assertEquals(2, guess.countryCode.length)
            assertEquals("locale", guess.source)
        }
    }

    private fun gregorian(localeId: String): NSCalendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian).apply {
        locale = NSLocale(localeIdentifier = localeId)
        timeZone = NSTimeZone.timeZoneWithName("UTC")!!
    }

    @Test
    fun weekRulesComeFromTheCalendar() {
        assertEquals(WeekRules(DayOfWeek.SUNDAY, 1), iosWeekRules(gregorian("en_US")))
        assertEquals(WeekRules(DayOfWeek.MONDAY, 4), iosWeekRules(gregorian("de_DE")))
    }

    @Test
    fun weeksInAMonthMatchNSCalendar() {
        listOf("en_US", "de_DE", "ar_SA").forEach { localeId ->
            val calendar = gregorian(localeId)
            val rules = iosWeekRules(calendar)
            (2025..2026).forEach { year ->
                (1..12).forEach { month ->
                    val noon = LocalDateTime(year, month, 15, 12, 0).toInstant(TimeZone.UTC)
                    val date = NSDate.dateWithTimeIntervalSince1970(noon.epochSeconds.toDouble())
                    // NSCalendar numbers weeks as java.util.Calendar does (a short first week can be
                    // week 0), so the last week's number is location + length - 1.
                    val lastWeek = calendar.rangeOfUnit(NSCalendarUnitWeekOfMonth, inUnit = NSCalendarUnitMonth, forDate = date)
                        .useContents { (location + length - 1u).toInt() }
                    assertEquals(lastWeek, weeksInMonth(LocalDate(year, month, 15), rules), "$localeId $year-$month")
                }
            }
        }
    }
}
