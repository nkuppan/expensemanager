package com.naveenapps.expensemanager.core.data.repository.legacy

import android.content.Context
import com.naveenapps.expensemanager.core.common.R
import com.naveenapps.expensemanager.core.common.utils.toCompleteDate
import com.naveenapps.expensemanager.core.common.utils.toDate
import com.naveenapps.expensemanager.core.common.utils.toDateAndMonth
import com.naveenapps.expensemanager.core.common.utils.toMonthAndYear
import com.naveenapps.expensemanager.core.common.utils.toYear
import com.naveenapps.expensemanager.core.datastore.DateRangeDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.GroupType
import com.naveenapps.expensemanager.core.model.Resource
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * PINNED REFERENCE (OpenSpec change make-date-range-filter-multiplatform, design D1): the Android
 * DateRangeFilterRepositoryImpl as it was before the date-range filter moved to shared code, kept
 * verbatim except for the package, the Legacy name and an injected [now] and [timeZone] (with
 * core:common's range functions copied below, reading them). Since the shared model and interface
 * dropped the labels, it returns its own [LegacyDateRangeModel] and no longer implements
 * DateRangeFilterRepository. Test-only; don't change it.
 * DateRangeModel as it was, with the labels.
 **/
internal data class LegacyDateRangeModel(
    val name: String,
    val description: String,
    val type: DateRangeType,
    val dateRanges: List<Long>,
)

internal class LegacyDateRangeFilterRepositoryImpl(
    private val context: Context,
    private val dataStore: DateRangeDataStore,
    private val dispatcher: AppCoroutineDispatchers,
    private val now: () -> Instant,
    private val timeZone: () -> TimeZone,
) {

    // In-memory flag: resets to false on every app launch so dynamic filters always
    // start fresh. Set to true only while the user navigates forward/backward.
    //
    // @Volatile because it's written from setDateRanges()/setDateRangeFilterType() (which run
    // on dispatcher.io, a background dispatcher) and read from getOriginalDateRangeValues()
    // (which runs on whatever dispatcher collects the reactive GetDateRangeUseCase flow, e.g.
    // Main). Without it, a write on one thread isn't guaranteed to be visible to a read on
    // another, which could make forward/backward navigation intermittently appear to skip a
    // step (write lands, but a concurrently-running read still sees the old flag value).
    @Volatile
    private var isNavigated = false

    suspend fun getAllDateRanges(): Resource<List<LegacyDateRangeModel>> = Resource.Success(
        buildList {
            DateRangeType.entries.forEach {
                val dateRanges = getCurrentDateRanges(it)
                add(
                    LegacyDateRangeModel(
                        name = getDateRangeFilterRangeName(it),
                        description = getDateRangeName(dateRanges, it),
                        type = it,
                        dateRanges = dateRanges,
                    ),
                )
            }
        },
    )

    fun getDateRangeFilterType(): Flow<DateRangeType> = dataStore.getFilterType()

    fun getDateRangeTimeFrame(): Flow<List<Long>?> = dataStore.getDateRanges()

    suspend fun getDateRangeFilterRangeName(dateRangeType: DateRangeType): String = when (dateRangeType) {
        DateRangeType.TODAY -> context.getString(R.string.today)
        DateRangeType.THIS_WEEK -> context.getString(R.string.this_week)
        DateRangeType.THIS_MONTH -> context.getString(R.string.this_month)
        DateRangeType.THIS_YEAR -> context.getString(R.string.this_year)
        DateRangeType.CUSTOM -> context.getString(R.string.custom)
        DateRangeType.ALL -> context.getString(R.string.all_time)
    }

    suspend fun getDateRangeFilterTypeString(dateRangeType: DateRangeType): LegacyDateRangeModel = LegacyDateRangeModel(
        name = getDateRangeFilterRangeName(dateRangeType),
        description = getFilterDateValue(dateRangeType),
        type = dateRangeType,
        dateRanges = getOriginalDateRangeValues(dateRangeType),
    )

    suspend fun setDateRangeFilterType(dateRangeType: DateRangeType): Resource<Boolean> = withContext(dispatcher.io) {
        // Flip the flag *before* writing, since the write is what triggers the reactive
        // date-range flow to re-read this repository's state. If the flag flipped after,
        // a concurrent re-read could still observe the old value and use a stale range.
        isNavigated = false
        dataStore.setFilterType(dateRangeType)
        return@withContext Resource.Success(true)
    }

    suspend fun setDateRanges(dateRanges: List<Instant>): Resource<Boolean> = withContext(dispatcher.io) {
        // Same ordering fix as setDateRangeFilterType(): flip the flag *before* persisting,
        // so that once the reactive flow observes this write, isNavigated is already true
        // and it reads back the range we just stored instead of recomputing "current period"
        // and appearing to ignore the navigation (see MoveDateRangeForwardUseCase/
        // MoveDateRangeBackwardUseCase, which call this after computing the next/previous
        // range).
        isNavigated = true
        dataStore.setDateRanges(dateRanges[0].toEpochMilliseconds(), dateRanges[1].toEpochMilliseconds())
        return@withContext Resource.Success(true)
    }

    private suspend fun getOriginalDateRangeValues(dateRangeType: DateRangeType): List<Long> {
        if (!isNavigated && dateRangeType != DateRangeType.ALL && dateRangeType != DateRangeType.CUSTOM) {
            return getCurrentDateRanges(dateRangeType)
        }
        return getDateRange() ?: getCurrentDateRanges(dateRangeType)
    }

    private fun getCurrentDateRanges(dateRangeType: DateRangeType): List<Long> = when (dateRangeType) {
        DateRangeType.TODAY -> getTodayRange(timeZone(), now())
        DateRangeType.THIS_WEEK -> getThisWeekRange(timeZone(), now())
        DateRangeType.THIS_MONTH -> getThisMonthRange(timeZone(), now())
        DateRangeType.THIS_YEAR -> getThisYearRange(timeZone(), now())
        DateRangeType.ALL -> listOf(0, Long.MAX_VALUE)
        DateRangeType.CUSTOM -> now().toEpochMilliseconds().let { listOf(it, it) }
    }

    private suspend fun getDateRange(): List<Long>? = dataStore.getDateRanges().firstOrNull()

    private suspend fun getFilterDateValue(dateRangeType: DateRangeType): String {
        val dateRanges = getOriginalDateRangeValues(dateRangeType)
        return getDateRangeName(dateRanges, dateRangeType)
    }

    private fun getDateRangeName(
        dateRanges: List<Long>,
        dateRangeType: DateRangeType,
    ): String {
        val fromDate = Instant.fromEpochMilliseconds(dateRanges[0])
        val toDate = Instant.fromEpochMilliseconds(dateRanges[1])

        return when (dateRangeType) {
            DateRangeType.TODAY -> fromDate.toCompleteDate()

            DateRangeType.THIS_MONTH -> fromDate.toMonthAndYear()

            DateRangeType.THIS_YEAR -> fromDate.toYear()

            DateRangeType.ALL -> ""

            DateRangeType.THIS_WEEK,
            DateRangeType.CUSTOM,
            -> getFormattedDateRangeString(fromDate, toDate)
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun getFormattedDateRangeString(fromDate: Instant, toDate: Instant): String {
        val fromDateTime = fromDate.toLocalDateTime(TimeZone.UTC)
        val toDateTime = toDate.toLocalDateTime(TimeZone.UTC)

        return if (fromDateTime.year == toDateTime.year) {
            if (fromDateTime.month.number == toDateTime.month.number) {
                "${fromDate.toDate()} - ${toDate.toCompleteDate()}"
            } else {
                "${fromDate.toDateAndMonth()} - ${toDate.toCompleteDate()}"
            }
        } else {
            "${fromDate.toCompleteDate()}-${toDate.toCompleteDate()}"
        }
    }

    @OptIn(ExperimentalTime::class)
    suspend fun getTransactionGroupType(
        dateRangeType: DateRangeType,
    ): GroupType = withContext(dispatcher.computation) {
        val dateRanges = getOriginalDateRangeValues(dateRangeType)
        val fromDateTime =
            Instant.fromEpochMilliseconds(dateRanges[0]).toLocalDateTime(TimeZone.UTC)
        val toDateTime = Instant.fromEpochMilliseconds(dateRanges[1]).toLocalDateTime(TimeZone.UTC)

        var isCrossingYears = false
        var isCrossingMonths = false

        if (fromDateTime.year == toDateTime.year) {
            if (fromDateTime.month.number != toDateTime.month.number) {
                isCrossingMonths = true
            }
        } else {
            isCrossingYears = true
        }

        return@withContext when (dateRangeType) {
            DateRangeType.THIS_YEAR -> {
                GroupType.MONTH
            }

            DateRangeType.THIS_MONTH,
            DateRangeType.THIS_WEEK,
            DateRangeType.TODAY,
            -> {
                GroupType.DATE
            }

            DateRangeType.ALL,
            DateRangeType.CUSTOM,
            -> {
                if (isCrossingYears) {
                    GroupType.YEAR
                } else if (isCrossingMonths) {
                    GroupType.MONTH
                } else {
                    GroupType.DATE
                }
            }
        }
    }
}

// core:common's range functions as they were (DateUtils.kt), reading the injected clock and zone.

private fun getTodayRange(timeZone: TimeZone, now: Instant): List<Long> {
    val todayStartTime = now.toLocalDateTime(timeZone).date
    val nextDateStartTime = todayStartTime.plus(1, DateTimeUnit.DAY)
    return listOf(
        todayStartTime.atStartOfDayIn(timeZone).toEpochMilliseconds(),
        nextDateStartTime.atStartOfDayIn(timeZone).toEpochMilliseconds(),
    )
}

private fun getThisWeekRange(timeZone: TimeZone, now: Instant): List<Long> {
    val todayDateTime = now.toLocalDateTime(timeZone)
    val startOfTheWeekDay =
        todayDateTime.date.minus(todayDateTime.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
    val endTimeOfTheWeek = startOfTheWeekDay.plus(1, DateTimeUnit.WEEK)
    return listOf(
        startOfTheWeekDay.atStartOfDayIn(timeZone).toEpochMilliseconds(),
        endTimeOfTheWeek.atStartOfDayIn(timeZone).toEpochMilliseconds(),
    )
}

private fun getThisMonthRange(timeZone: TimeZone, now: Instant): List<Long> {
    val todayDateTime = now.toLocalDateTime(timeZone)
    val startOfTheWeekDay = todayDateTime.date.minus(todayDateTime.dayOfMonth - 1, DateTimeUnit.DAY)
    val endTimeOfTheWeek = startOfTheWeekDay.plus(1, DateTimeUnit.MONTH)
    return listOf(
        startOfTheWeekDay.atStartOfDayIn(timeZone).toEpochMilliseconds(),
        endTimeOfTheWeek.atStartOfDayIn(timeZone).toEpochMilliseconds(),
    )
}

private fun getThisYearRange(timeZone: TimeZone, now: Instant): List<Long> {
    val todayDateTime = now.toLocalDateTime(timeZone)
    val startOfTheWeekDay = todayDateTime.date.minus(todayDateTime.dayOfYear - 1, DateTimeUnit.DAY)
    val endTimeOfTheWeek = startOfTheWeekDay.plus(1, DateTimeUnit.YEAR)
    return listOf(
        startOfTheWeekDay.atStartOfDayIn(timeZone).toEpochMilliseconds(),
        endTimeOfTheWeek.atStartOfDayIn(timeZone).toEpochMilliseconds(),
    )
}
