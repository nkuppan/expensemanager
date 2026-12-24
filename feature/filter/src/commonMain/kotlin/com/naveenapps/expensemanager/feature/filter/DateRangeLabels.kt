package com.naveenapps.expensemanager.feature.filter

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.feature.filter.resources.Res
import com.naveenapps.expensemanager.feature.filter.resources.custom
import com.naveenapps.expensemanager.feature.filter.resources.date_range_all_time
import com.naveenapps.expensemanager.feature.filter.resources.date_range_this_month
import com.naveenapps.expensemanager.feature.filter.resources.date_range_this_week
import com.naveenapps.expensemanager.feature.filter.resources.date_range_this_year
import com.naveenapps.expensemanager.feature.filter.resources.date_range_today
import org.jetbrains.compose.resources.stringResource

/** The period's name, e.g. "This Month". */
@Composable
internal fun dateRangeName(type: DateRangeType): String = stringResource(
    when (type) {
        DateRangeType.TODAY -> Res.string.date_range_today
        DateRangeType.THIS_WEEK -> Res.string.date_range_this_week
        DateRangeType.THIS_MONTH -> Res.string.date_range_this_month
        DateRangeType.THIS_YEAR -> Res.string.date_range_this_year
        DateRangeType.CUSTOM -> Res.string.custom
        DateRangeType.ALL -> Res.string.date_range_all_time
    },
)

/**
 * The period's dates ("November 2026", "1 Nov - 30 Nov 2026", or "" for all time). Android keeps
 * core:common's DateRangeText (pinned by DateRangeEquivalenceTest); iOS formats with the user's
 * date setting.
 */
expect fun dateRangeDescription(range: DateRangeModel): String

/** "This Month (November 2026)", or just the name when there are no dates (all time). */
@Composable
fun dateRangeNameWithDates(range: DateRangeModel): String {
    val name = dateRangeName(range.type)
    val description = dateRangeDescription(range)
    return if (description.isNotEmpty()) "$name ($description)" else name
}

/** An enum's name as a label: "TRANSFER" becomes "Transfer". */
internal fun Enum<*>.toLabel(): String = name.lowercase().replaceFirstChar { it.titlecase() }
