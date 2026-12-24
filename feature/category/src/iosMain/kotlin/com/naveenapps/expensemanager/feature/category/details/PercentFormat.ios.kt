package com.naveenapps.expensemanager.feature.category.details

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterPercentStyle

internal actual fun formatPercent(fraction: Double): String {
    val formatter = NSNumberFormatter().apply { numberStyle = NSNumberFormatterPercentStyle }
    return formatter.stringFromNumber(NSNumber(fraction)) ?: "${(fraction * 100).toInt()}%"
}
