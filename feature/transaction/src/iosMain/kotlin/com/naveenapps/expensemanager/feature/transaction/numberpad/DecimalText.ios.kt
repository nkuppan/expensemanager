package com.naveenapps.expensemanager.feature.transaction.numberpad

import kotlin.math.PI
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterRoundHalfUp
import platform.Foundation.currentLocale

// Like Java's %.2f: the current locale's separator, two decimals, half up, no grouping.
internal actual fun formatTwoDecimals(value: Double): String {
    val formatter = NSNumberFormatter().apply {
        locale = NSLocale.currentLocale
        numberStyle = NSNumberFormatterDecimalStyle
        usesGroupingSeparator = false
        minimumFractionDigits = 2u
        maximumFractionDigits = 2u
        roundingMode = NSNumberFormatterRoundHalfUp
    }
    return formatter.stringFromNumber(NSNumber(value)) ?: plainDecimalText(value.toString())
}

internal actual fun Double.toPlainDecimalString(): String = plainDecimalText(toString())

internal actual fun degreesToRadians(degrees: Double): Double = degrees / 180.0 * PI
