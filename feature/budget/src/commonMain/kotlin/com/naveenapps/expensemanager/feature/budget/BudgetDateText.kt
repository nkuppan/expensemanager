package com.naveenapps.expensemanager.feature.budget

import androidx.compose.runtime.Composable
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** "October 2026" in the user's language (Android: the configuration's locale, iOS: the current locale). */
@Composable
internal expect fun rememberMonthYearFormatter(): (LocalDate) -> String

/** "October" in the user's language. */
@Composable
internal expect fun rememberMonthNameFormatter(): (LocalDate) -> String

/** `12.5f` as "12.50 %" in the current locale. */
internal expect fun Float.toPercentLabel(): String

internal fun Instant.toBudgetDate(): LocalDate = toLocalDateTime(TimeZone.currentSystemDefault()).date

internal fun Instant.toYearInt(): Int = toBudgetDate().year

internal fun Instant.toYear(): String = toYearInt().toString()

internal fun Instant.toMonth(): Int = toBudgetDate().monthNumber
