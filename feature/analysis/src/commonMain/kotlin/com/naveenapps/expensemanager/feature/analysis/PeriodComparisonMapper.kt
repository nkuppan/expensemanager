package com.naveenapps.expensemanager.feature.analysis

import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.PeriodComparison
import com.naveenapps.expensemanager.core.model.changeRatio
import kotlin.math.abs
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** "3 Oct" or, with the year, "3 Oct 2026" in the user's language (Android: java.time, iOS: NSDateFormatter). */
internal expect fun formatDayMonth(date: LocalDate, withYear: Boolean): String

/** Null when neither period has any income or expense (nothing worth showing). */
internal fun PeriodComparison.toUi(
    zone: TimeZone = TimeZone.currentSystemDefault(),
    dayMonth: (LocalDate, Boolean) -> String = ::formatDayMonth,
    format: (Double) -> String,
): PeriodComparisonUi? {
    if (currentExpense == 0.0 && previousExpense == 0.0 && currentIncome == 0.0 && previousIncome == 0.0) {
        return null
    }
    val withYear = type == DateRangeType.THIS_YEAR || type == DateRangeType.CUSTOM
    return PeriodComparisonUi(
        title = when (type) {
            DateRangeType.TODAY -> CompareTitle.DAY
            DateRangeType.THIS_WEEK -> CompareTitle.WEEK
            DateRangeType.THIS_MONTH -> CompareTitle.MONTH
            DateRangeType.THIS_YEAR -> CompareTitle.YEAR
            else -> CompareTitle.CUSTOM
        },
        periodsLabel = "${rangeLabel(currentStart, currentEnd, zone, dayMonth, withYear)} vs " +
            rangeLabel(previousStart, previousEnd, zone, dayMonth, withYear),
        expense = ComparisonMetricUi(format(currentExpense), format(previousExpense), changeRatio(currentExpense, previousExpense)),
        income = ComparisonMetricUi(format(currentIncome), format(previousIncome), changeRatio(currentIncome, previousIncome)),
        categoryChanges = categoryChanges.map {
            val increase = it.difference > 0
            CategoryChangeUi(
                category = it.category,
                current = format(it.current),
                previous = format(it.previous),
                difference = (if (increase) "+" else "−") + format(abs(it.difference)),
                isIncrease = increase,
            )
        },
    )
}

/** "1–3 Oct", "3 Oct" or, across months, "28 Sep – 3 Oct". [endExclusive] is the window end. */
private fun rangeLabel(
    start: Long,
    endExclusive: Long,
    zone: TimeZone,
    dayMonth: (LocalDate, Boolean) -> String,
    withYear: Boolean,
): String {
    val first = Instant.fromEpochMilliseconds(start).toLocalDateTime(zone).date
    val last = Instant.fromEpochMilliseconds(endExclusive - 1).toLocalDateTime(zone).date.coerceAtLeast(first)
    return when {
        first == last -> dayMonth(last, withYear)

        first.month == last.month && first.year == last.year ->
            "${first.dayOfMonth}–${dayMonth(last, withYear)}"

        else -> "${dayMonth(first, withYear && first.year != last.year)} – ${dayMonth(last, withYear)}"
    }
}
