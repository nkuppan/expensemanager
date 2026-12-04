package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.foundation.WeekRules
import java.util.Calendar
import kotlinx.datetime.DayOfWeek

/** The default locale's week rules, from `Calendar.getInstance()` (Calendar.SUNDAY = 1 … SATURDAY = 7). */
internal fun androidWeekRules(calendar: Calendar = Calendar.getInstance()): WeekRules = WeekRules(
    firstDayOfWeek = DayOfWeek(if (calendar.firstDayOfWeek == Calendar.SUNDAY) 7 else calendar.firstDayOfWeek - 1),
    minimalDaysInFirstWeek = calendar.minimalDaysInFirstWeek,
)
