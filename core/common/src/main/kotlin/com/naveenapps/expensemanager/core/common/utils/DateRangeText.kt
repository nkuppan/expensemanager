package com.naveenapps.expensemanager.core.common.utils

import android.content.Context
import com.naveenapps.expensemanager.core.common.R
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

/**
 * The labels of the date-range filter on Android, exactly as the repository built them before the
 * filter became shared data (OpenSpec change make-date-range-filter-multiplatform, design D2;
 * pinned by DateRangeEquivalenceTest): [name] "This Month", [description] "November 2026".
 */
object DateRangeText {

    fun name(context: Context, type: DateRangeType): String = context.getString(
        when (type) {
            DateRangeType.TODAY -> R.string.today
            DateRangeType.THIS_WEEK -> R.string.this_week
            DateRangeType.THIS_MONTH -> R.string.this_month
            DateRangeType.THIS_YEAR -> R.string.this_year
            DateRangeType.CUSTOM -> R.string.custom
            DateRangeType.ALL -> R.string.all_time
        },
    )

    /** "This Month (November 2026)", or just the name when there are no dates (all time). */
    fun nameWithDates(context: Context, range: DateRangeModel): String {
        val description = description(range)
        return if (description.isNotEmpty()) "${name(context, range.type)} ($description)" else name(context, range.type)
    }

    /** The period's dates: a day, a month, a year, "from - to", or "" for all time. */
    fun description(range: DateRangeModel): String {
        val fromDate = Instant.fromEpochMilliseconds(range.dateRanges[0])
        val toDate = Instant.fromEpochMilliseconds(range.dateRanges[1])

        return when (range.type) {
            DateRangeType.TODAY -> fromDate.toCompleteDate()

            DateRangeType.THIS_MONTH -> fromDate.toMonthAndYear()

            DateRangeType.THIS_YEAR -> fromDate.toYear()

            DateRangeType.ALL -> ""

            DateRangeType.THIS_WEEK,
            DateRangeType.CUSTOM,
            -> formattedRange(fromDate, toDate)
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun formattedRange(fromDate: Instant, toDate: Instant): String {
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
}
