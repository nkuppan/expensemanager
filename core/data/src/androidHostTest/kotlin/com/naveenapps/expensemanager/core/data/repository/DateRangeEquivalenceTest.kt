package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.naveenapps.expensemanager.core.common.utils.DateRangeText
import com.naveenapps.expensemanager.core.data.repository.legacy.LegacyDateRangeFilterRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.legacy.LegacyDateRangeModel
import com.naveenapps.expensemanager.core.datastore.DateRangeDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.foundation.endOfDayMillis
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.DateRangeFilterRepository
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The date-range filter against the previous Android implementation (OpenSpec change
 * make-date-range-filter-multiplatform, design D1): the shared repository and Android's
 * DateRangeText, at the same clock, time zone and locale, must give the same ranges, group types
 * and labels as before, except This week on a Sunday (design D3).
 */
@RunWith(AndroidJUnit4::class)
class DateRangeEquivalenceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dispatchers = AppCoroutineDispatchers(Dispatchers.Unconfined, Dispatchers.Unconfined, Dispatchers.Unconfined)
    private val scopes = mutableListOf<CoroutineScope>()
    private val originalZone: java.util.TimeZone = java.util.TimeZone.getDefault()
    private val originalLocale: Locale = Locale.getDefault()

    @After
    fun tearDown() {
        scopes.forEach { it.cancel() }
        java.util.TimeZone.setDefault(originalZone)
        Locale.setDefault(originalLocale)
    }

    private fun dataStore(): DateRangeDataStore {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob()).also(scopes::add)
        val file = File(context.filesDir, "date-range-${UUID.randomUUID()}.preferences_pb")
        return DateRangeDataStore(PreferenceDataStoreFactory.create(scope = scope) { file })
    }

    /** The legacy and the shared repository at [now] in [zoneId], each with its own store. */
    private fun repositories(now: Instant, zoneId: String): Pair<LegacyDateRangeFilterRepositoryImpl, DateRangeFilterRepository> {
        val zone = TimeZone.of(zoneId)
        // The labels and the stored custom range use the JVM's default zone, as on a phone.
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(zoneId))
        val clock = object : Clock {
            override fun now(): Instant = now
        }
        return LegacyDateRangeFilterRepositoryImpl(context, dataStore(), dispatchers, { now }, { zone }) to
            DateRangeFilterRepositoryImpl(dataStore(), dispatchers, clock, { zone })
    }

    @Test
    fun rangesGroupTypesAndLabelsMatchInEveryZone() = runBlocking {
        ZONES.forEach { zoneId ->
            MOMENTS.forEach { moment ->
                val zone = TimeZone.of(zoneId)
                val (legacy, current) = repositories(moment.toInstant(zone), zoneId)
                val isSunday = moment.date.dayOfWeek == DayOfWeek.SUNDAY
                DateRangeType.entries.forEach { type ->
                    val where = "$zoneId $moment $type"
                    if (isSunday && type == DateRangeType.THIS_WEEK) {
                        // The one intended difference (design D3): a Sunday starts its own week.
                        val week = current.getDateRangeModel(type).dateRanges
                        val sunday = moment.date
                        assertEquals(
                            listOf(sunday.atStartOfDayIn(zone).toEpochMilliseconds(), sunday.plus(1, DateTimeUnit.WEEK).atStartOfDayIn(zone).toEpochMilliseconds()),
                            week,
                            where,
                        )
                    } else {
                        assertEquals(legacy.getDateRangeFilterTypeString(type), current.labelled(type), where)
                    }
                    assertEquals(legacy.getTransactionGroupType(type), current.getTransactionGroupType(type), where)
                }
                assertEquals(legacy.all(isSunday), current.allLabelled(isSunday), "$zoneId $moment all")
            }
        }
    }

    /** The shared model with its Android labels, in the legacy shape, to compare with the old code. */
    private fun DateRangeModel.labelled(): LegacyDateRangeModel = LegacyDateRangeModel(
        name = DateRangeText.name(context, type),
        description = DateRangeText.description(this),
        type = type,
        dateRanges = dateRanges,
    )

    private suspend fun DateRangeFilterRepository.labelled(type: DateRangeType): LegacyDateRangeModel = getDateRangeModel(type).labelled()

    private suspend fun DateRangeFilterRepository.allLabelled(isSunday: Boolean): List<LegacyDateRangeModel> = (getAllDateRanges() as Resource.Success).data.map { it.labelled() }.filterNot { isSunday && it.type == DateRangeType.THIS_WEEK }

    private suspend fun LegacyDateRangeFilterRepositoryImpl.all(isSunday: Boolean): List<LegacyDateRangeModel> = (getAllDateRanges() as Resource.Success).data.filterNot { isSunday && it.type == DateRangeType.THIS_WEEK }

    @Test
    fun english() = labelsMatch("en")

    @Test
    @Config(qualifiers = "de")
    fun german() = labelsMatch("de")

    @Test
    @Config(qualifiers = "ar")
    fun arabic() = labelsMatch("ar")

    @Test
    @Config(qualifiers = "ja")
    fun japanese() = labelsMatch("ja")

    /** Custom ranges within a month, across months and across years, and a navigated month. */
    private fun labelsMatch(language: String) = runBlocking {
        Locale.setDefault(Locale.forLanguageTag(language))
        val zoneId = "Asia/Kolkata"
        val zone = TimeZone.of(zoneId)
        val now = LocalDateTime(2026, 12, 9, 10, 0).toInstant(zone)
        val customRanges = listOf(
            LocalDateTime(2026, 12, 3, 0, 0) to LocalDateTime(2026, 12, 20, 0, 0),
            LocalDateTime(2026, 11, 20, 0, 0) to LocalDateTime(2026, 12, 5, 0, 0),
            LocalDateTime(2026, 12, 20, 0, 0) to LocalDateTime(2027, 1, 10, 0, 0),
        )
        customRanges.forEach { (from, to) ->
            val (legacy, current) = repositories(now, zoneId)
            val range = listOf(from.toInstant(zone), to.toInstant(zone))
            legacy.setDateRangeFilterType(DateRangeType.CUSTOM)
            legacy.setDateRanges(range)
            current.setDateRangeFilterType(DateRangeType.CUSTOM)
            current.setDateRanges(range)
            val where = "$language custom $from–$to"
            // The intended difference: a custom range's end day is kept whole (the end bound
            // moves to the last millisecond of the picked day), so BETWEEN keeps that day.
            val legacyCustom = legacy.getDateRangeFilterTypeString(DateRangeType.CUSTOM)
            val expectedCustom = legacyCustom.copy(
                dateRanges = listOf(
                    legacyCustom.dateRanges[0],
                    Instant.fromEpochMilliseconds(legacyCustom.dateRanges[1]).toLocalDateIn(zone).endOfDayMillis(zone),
                ),
            )
            assertEquals(expectedCustom, current.labelled(DateRangeType.CUSTOM), where)
            assertEquals(legacy.all(isSunday = false), current.allLabelled(isSunday = false), where)
        }

        val (legacy, current) = repositories(now, zoneId)
        val october = listOf(LocalDateTime(2026, 10, 1, 0, 0).toInstant(zone), LocalDateTime(2026, 11, 1, 0, 0).toInstant(zone))
        legacy.setDateRangeFilterType(DateRangeType.THIS_MONTH)
        legacy.setDateRanges(october)
        current.setDateRangeFilterType(DateRangeType.THIS_MONTH)
        current.setDateRanges(october)
        assertEquals(
            legacy.getDateRangeFilterTypeString(DateRangeType.THIS_MONTH),
            current.labelled(DateRangeType.THIS_MONTH),
            "$language navigated month",
        )
    }

    private companion object {
        val ZONES = listOf("UTC", "Asia/Kolkata", "America/New_York", "Europe/Berlin")

        /** Every weekday of one week, year and month ends, and daylight-saving changes. */
        val MOMENTS: List<LocalDateTime> = (6..12).map { day -> LocalDateTime(2026, 12, day, 10, 0) } + listOf(
            LocalDateTime(2026, 12, 31, 23, 30),
            LocalDateTime(2027, 1, 1, 0, 30),
            LocalDateTime(2026, 2, 28, 12, 0),
            LocalDateTime(2026, 3, 8, 12, 0),
            LocalDateTime(2026, 3, 29, 12, 0),
            LocalDateTime(2026, 11, 1, 12, 0),
        )
    }
}
