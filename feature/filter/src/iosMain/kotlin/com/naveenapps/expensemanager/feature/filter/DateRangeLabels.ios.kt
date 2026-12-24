package com.naveenapps.expensemanager.feature.filter

import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.settings.display.toDisplayDate
import kotlin.time.Instant

actual fun dateRangeDescription(range: DateRangeModel): String {
    if (range.type == DateRangeType.ALL) return ""
    val from = Instant.fromEpochMilliseconds(range.dateRanges[0])
    val to = Instant.fromEpochMilliseconds(range.dateRanges[1])
    return if (range.type == DateRangeType.TODAY) from.toDisplayDate() else "${from.toDisplayDate()} - ${to.toDisplayDate()}"
}
