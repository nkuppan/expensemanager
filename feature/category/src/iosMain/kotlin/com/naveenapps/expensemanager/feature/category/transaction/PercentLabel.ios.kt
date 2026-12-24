package com.naveenapps.expensemanager.feature.category.transaction

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle

internal actual fun Float.toPercentLabel(): String {
    val formatter = NSNumberFormatter()
    formatter.numberStyle = NSNumberFormatterDecimalStyle
    formatter.minimumFractionDigits = 2uL
    formatter.maximumFractionDigits = 2uL
    return (formatter.stringFromNumber(NSNumber(this)) ?: toString()) + " %"
}
