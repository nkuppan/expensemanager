package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.foundation.weeksInMonth
import com.naveenapps.expensemanager.core.foundation.weeksInYear
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Test

/**
 * The shared week maths against `java.util.Calendar`, which the Android repository used before
 * (OpenSpec change add-ios-platform-repositories, design D2).
 */
class WeekCountEquivalenceTest {

    private val originalLocale: Locale = Locale.getDefault()
    private val originalZone: TimeZone = TimeZone.getDefault()

    @After
    fun restore() {
        Locale.setDefault(originalLocale)
        TimeZone.setDefault(originalZone)
    }

    @Test
    fun everyMonthAndYearUnderEveryRule() {
        (Calendar.SUNDAY..Calendar.SATURDAY).forEach { firstDay ->
            (1..7).forEach { minimalDays ->
                val calendar = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
                    firstDayOfWeek = firstDay
                    minimalDaysInFirstWeek = minimalDays
                }
                val rules = androidWeekRules(calendar)
                (1990..2100).forEach { year ->
                    calendar.clear()
                    calendar.set(year, Calendar.JANUARY, 1, 12, 0)
                    assertEquals(calendar.getActualMaximum(Calendar.WEEK_OF_YEAR), weeksInYear(year, rules), "$year $firstDay/$minimalDays")
                    (1..12).forEach { month ->
                        calendar.clear()
                        calendar.set(year, month - 1, 15, 12, 0)
                        assertEquals(
                            calendar.getActualMaximum(Calendar.WEEK_OF_MONTH),
                            weeksInMonth(LocalDate(year, month, 15), rules),
                            "$year-$month $firstDay/$minimalDays",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun theRepositoryMatchesCalendarInRealLocales() {
        listOf("en-US", "en-GB", "de-DE", "fr-FR", "ar-SA", "ja-JP", "hi-IN").forEach { tag ->
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
            val repository = CalendarWeeksRepositoryImpl(rules = { androidWeekRules() })
            (2024..2027).forEach { year ->
                (0..11).forEach { month ->
                    listOf(1, 15, 28).forEach { day ->
                        val calendar = Calendar.getInstance(locale).apply {
                            clear()
                            set(year, month, day, 9, 30)
                        }
                        val at = Instant.fromEpochMilliseconds(calendar.timeInMillis)
                        val where = "$tag $year-${month + 1}-$day"
                        assertEquals(calendar.getActualMaximum(Calendar.WEEK_OF_MONTH), repository.weeksInMonthOf(at), where)
                        assertEquals(calendar.getActualMaximum(Calendar.WEEK_OF_YEAR), repository.weeksInYearOf(at), where)
                    }
                }
            }
        }
    }
}
