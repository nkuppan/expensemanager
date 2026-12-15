package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.DateRangeDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.foundation.endOfDayMillis
import com.naveenapps.expensemanager.core.foundation.getThisMonthRange
import com.naveenapps.expensemanager.core.foundation.getThisWeekRange
import com.naveenapps.expensemanager.core.foundation.getThisYearRange
import com.naveenapps.expensemanager.core.foundation.getTodayRange
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.GroupType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.DateRangeFilterRepository
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

/**
 * The period filter, on every platform (OpenSpec change make-date-range-filter-multiplatform):
 * the selected type and custom range (stored), the range each type shows now, moving forward and
 * back, and the chart grouping. Data only; the UI builds the labels.
 */
class DateRangeFilterRepositoryImpl(
    private val dataStore: DateRangeDataStore,
    private val dispatcher: AppCoroutineDispatchers,
    private val clock: Clock = Clock.System,
    // Read on every call, so a change of the device's time zone is followed as before.
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : DateRangeFilterRepository {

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

    override suspend fun getAllDateRanges(): Resource<List<DateRangeModel>> = Resource.Success(
        DateRangeType.entries.map { type -> DateRangeModel(type = type, dateRanges = getCurrentDateRanges(type)) },
    )

    override fun getDateRangeFilterType(): Flow<DateRangeType> = dataStore.getFilterType()

    override fun getDateRangeTimeFrame(): Flow<List<Long>?> = dataStore.getDateRanges()

    override suspend fun getDateRangeModel(dateRangeType: DateRangeType): DateRangeModel = DateRangeModel(
        type = dateRangeType,
        dateRanges = getOriginalDateRangeValues(dateRangeType),
    )

    override suspend fun setDateRangeFilterType(dateRangeType: DateRangeType): Resource<Boolean> = withContext(dispatcher.io) {
        // Flip the flag *before* writing, since the write is what triggers the reactive
        // date-range flow to re-read this repository's state. If the flag flipped after,
        // a concurrent re-read could still observe the old value and use a stale range.
        isNavigated = false
        dataStore.setFilterType(dateRangeType)
        return@withContext Resource.Success(true)
    }

    override suspend fun setDateRanges(dateRanges: List<Instant>): Resource<Boolean> = withContext(dispatcher.io) {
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
        val stored = if (!isNavigated && dateRangeType != DateRangeType.ALL && dateRangeType != DateRangeType.CUSTOM) {
            null
        } else {
            getDateRange()
        }
        val values = stored ?: getCurrentDateRanges(dateRangeType)
        return if (dateRangeType == DateRangeType.CUSTOM && stored != null) {
            values.withInclusiveEndDay()
        } else {
            values
        }
    }

    /**
     * The custom range picker stores both bounds at the start of the picked day, but the user
     * picked the whole day. Extend the end bound to the last millisecond of that day (same
     * inclusive-end convention as the budget period bounds) so BETWEEN queries keep the end day
     * inside the range — otherwise every custom range silently loses its last day and a
     * single-day range matches nothing. Normalized on read, so previously saved ranges are
     * repaired too; built-in ranges already end at the start of their next period.
     */
    private fun List<Long>.withInclusiveEndDay(): List<Long> = if (size == 2) {
        val zone = timeZone()
        listOf(this[0], Instant.fromEpochMilliseconds(this[1]).toLocalDateIn(zone).endOfDayMillis(zone))
    } else {
        this
    }

    private fun getCurrentDateRanges(dateRangeType: DateRangeType): List<Long> = when (dateRangeType) {
        DateRangeType.TODAY -> getTodayRange(timeZone(), clock.now())
        DateRangeType.THIS_WEEK -> getThisWeekRange(timeZone(), clock.now())
        DateRangeType.THIS_MONTH -> getThisMonthRange(timeZone(), clock.now())
        DateRangeType.THIS_YEAR -> getThisYearRange(timeZone(), clock.now())
        DateRangeType.ALL -> listOf(0, Long.MAX_VALUE)
        DateRangeType.CUSTOM -> clock.now().toEpochMilliseconds().let { listOf(it, it) }
    }

    private suspend fun getDateRange(): List<Long>? = dataStore.getDateRanges().firstOrNull()

    @OptIn(ExperimentalTime::class)
    override suspend fun getTransactionGroupType(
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
