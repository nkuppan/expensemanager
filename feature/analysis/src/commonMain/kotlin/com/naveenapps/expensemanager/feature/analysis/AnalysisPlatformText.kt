package com.naveenapps.expensemanager.feature.analysis

import kotlinx.datetime.DayOfWeek

// Text the charts and insights need from the platform (OpenSpec change move-analysis-to-common).

/** The axis's compact amount: "1.5k", "2.0M", or "950" (Android: core:common's getCompactNumber). */
internal expect fun formatCompactNumber(value: Double): String

/** "Monday" in the app's language, capitalised. */
internal expect fun DayOfWeek.fullName(): String

/** "Mon" in the app's language. */
internal expect fun DayOfWeek.shortName(): String
