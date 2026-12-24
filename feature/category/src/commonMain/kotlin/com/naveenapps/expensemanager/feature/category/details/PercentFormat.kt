package com.naveenapps.expensemanager.feature.category.details

/** `0.25` as the current locale's percent text (Android: NumberFormat, iOS: NSNumberFormatter). */
internal expect fun formatPercent(fraction: Double): String
