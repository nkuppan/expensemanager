package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.foundation.WeekRules
import kotlinx.datetime.DayOfWeek
import platform.Foundation.NSCalendar

/** The week rules of [calendar] (NSCalendar: firstWeekday 1 = Sunday … 7 = Saturday). */
internal fun iosWeekRules(calendar: NSCalendar = NSCalendar.currentCalendar): WeekRules {
    val firstWeekday = calendar.firstWeekday.toInt()
    return WeekRules(
        firstDayOfWeek = DayOfWeek(if (firstWeekday == 1) 7 else firstWeekday - 1),
        minimalDaysInFirstWeek = calendar.minimumDaysInFirstWeek.toInt(),
    )
}
