package com.naveenapps.expensemanager.feature.category.details

import java.text.NumberFormat

internal actual fun formatPercent(fraction: Double): String = NumberFormat.getPercentInstance().format(fraction)
