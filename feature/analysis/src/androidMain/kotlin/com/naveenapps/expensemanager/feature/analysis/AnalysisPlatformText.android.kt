package com.naveenapps.expensemanager.feature.analysis

import com.naveenapps.expensemanager.core.common.utils.getCompactNumber
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber

private fun DayOfWeek.javaDay(): java.time.DayOfWeek = java.time.DayOfWeek.of(isoDayNumber)

internal actual fun formatCompactNumber(value: Double): String = getCompactNumber(value)

internal actual fun DayOfWeek.fullName(): String = javaDay().getDisplayName(TextStyle.FULL, Locale.getDefault())
    .replaceFirstChar { it.titlecase(Locale.getDefault()) }

internal actual fun DayOfWeek.shortName(): String = javaDay().getDisplayName(TextStyle.SHORT, Locale.getDefault())
