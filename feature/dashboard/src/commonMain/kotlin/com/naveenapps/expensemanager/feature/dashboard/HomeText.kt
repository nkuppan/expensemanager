package com.naveenapps.expensemanager.feature.dashboard

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** "October 2026" for the month being viewed, in the user's language. */
internal expect fun formatMonthYear(month: Instant): String

/** The short month name on the Upcoming date tile ("Oct"), in the user's language. */
internal expect fun formatShortMonth(date: LocalDate): String

/** A share of a total as the locale writes it ("25%"); [fraction] is 0.25 for a quarter. */
internal expect fun formatPercent(fraction: Double): String
