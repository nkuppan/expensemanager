package com.naveenapps.expensemanager.feature.transaction.numberpad

import java.math.BigDecimal

internal actual fun formatTwoDecimals(value: Double): String = String.format("%.2f", value)

internal actual fun Double.toPlainDecimalString(): String = BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()

internal actual fun degreesToRadians(degrees: Double): Double = Math.toRadians(degrees)
