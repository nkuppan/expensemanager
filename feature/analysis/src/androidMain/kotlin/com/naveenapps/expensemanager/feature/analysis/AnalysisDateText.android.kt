package com.naveenapps.expensemanager.feature.analysis

import com.naveenapps.expensemanager.core.common.utils.toMonthAndYear
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate

internal actual fun formatMonthAndYear(date: LocalDate): String = date.toMonthAndYear()

internal actual fun formatDayMonth(date: LocalDate, withYear: Boolean): String = DateTimeFormatter.ofPattern(if (withYear) "d MMM yyyy" else "d MMM", Locale.getDefault()).format(date.toJavaLocalDate())
