package com.naveenapps.expensemanager.feature.transaction.numberpad

// The number pad's platform pieces (OpenSpec change make-transaction-form-multiplatform, design
// D4). Android keeps exactly what it ran before (`String.format`, `BigDecimal`, `Math.toRadians`),
// so its keypad behaves bit for bit as before; iOS gets the same rules in Kotlin and Foundation.

/** The keypad's result with two decimals, as `String.format("%.2f", value)` in the current locale. */
internal expect fun formatTwoDecimals(value: Double): String

/**
 * The amount as plain decimal text without trailing zeros, as
 * `BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()`: 120.0 → "120", 1.0E7 → "10000000".
 */
internal expect fun Double.toPlainDecimalString(): String

/** Degrees to radians, as `Math.toRadians`. */
internal expect fun degreesToRadians(degrees: Double): Double

/**
 * [plainDecimalText] for a number's shortest text (`Double.toString()` on every platform:
 * "120.0", "1.0E7", "1.0E-5", "-0.5"). Used by iOS; `DecimalTextEquivalenceTest` checks it equals
 * `BigDecimal.valueOf(d).stripTrailingZeros().toPlainString()` on the JVM.
 */
internal fun plainDecimalText(text: String): String {
    val negative = text.startsWith("-")
    val unsigned = text.removePrefix("-")
    val mantissa = unsigned.substringBefore('E').substringBefore('e')
    val exponent = unsigned.substringAfter('E', unsigned.substringAfter('e', "0")).toInt()
    val intPart = mantissa.substringBefore('.')
    val fracPart = mantissa.substringAfter('.', "")
    // All the digits, and where the decimal point sits within them.
    var digits = intPart + fracPart
    var point = intPart.length + exponent
    // Leading zeros carry no value.
    val leading = digits.length - digits.trimStart('0').length
    digits = digits.substring(leading)
    point -= leading
    if (digits.isEmpty()) return "0"
    // Trailing zeros go (stripTrailingZeros), shifting nothing: the point stays where it is.
    digits = digits.trimEnd('0')
    val body = when {
        point <= 0 -> "0." + "0".repeat(-point) + digits
        point >= digits.length -> digits + "0".repeat(point - digits.length)
        else -> digits.substring(0, point) + "." + digits.substring(point)
    }
    return if (negative) "-$body" else body
}
