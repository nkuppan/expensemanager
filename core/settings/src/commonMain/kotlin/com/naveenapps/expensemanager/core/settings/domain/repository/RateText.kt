package com.naveenapps.expensemanager.core.settings.domain.repository

/**
 * An exchange rate for an editable text field, in the locale's decimal separator and with every
 * digit: [NumberFormatRepository.formatForEditing] keeps two decimals, which is right for amounts
 * but turns a rate of 0.00714 into 0.01. [NumberFormatRepository.parseToDouble] reads back exactly
 * the same rate.
 */
fun NumberFormatRepository.formatRateForEditing(rate: Double): String {
    val plain = rate.toPlainText()
    // Only a plain "0,5" locale gets the comma; "." is accepted in every locale.
    return if (formatForEditing(0.5) == "0,5") plain.replace('.', ',') else plain
}

/** Like toString() without scientific notation (7.1E-5 → 0.000071) or a trailing ".0". */
private fun Double.toPlainText(): String {
    val text = toString()
    val mantissa = text.substringBefore('E')
    val exponent = text.substringAfter('E', "0").toInt()
    val sign = if (mantissa.startsWith('-')) "-" else ""
    val whole = mantissa.removePrefix("-").substringBefore('.')
    val fraction = mantissa.substringAfter('.', "")
    val point = whole.length + exponent
    var digits = whole + fraction
    if (point <= 0) digits = "0".repeat(1 - point) + digits
    val split = maxOf(point, 1)
    digits = digits.padEnd(split, '0')
    val decimals = digits.drop(split).trimEnd('0')
    return sign + digits.take(split) + if (decimals.isEmpty()) "" else ".$decimals"
}
