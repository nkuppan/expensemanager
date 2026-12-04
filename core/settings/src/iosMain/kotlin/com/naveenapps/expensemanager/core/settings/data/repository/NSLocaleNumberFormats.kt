package com.naveenapps.expensemanager.core.settings.data.repository

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterRoundHalfEven
import platform.Foundation.currentLocale

/**
 * [LocaleNumberFormats] for one [NSLocale] through `NSNumberFormatter` (OpenSpec change
 * make-core-settings-multiplatform, design D1): the same settings as Android's java.text formats
 * (decimal style, at most two decimals, half-even rounding), and strict parsing, so a partly
 * numeric string is rejected. NSNumberFormatter isn't safe to share between threads, so every
 * call uses its own.
 */
internal class NSLocaleNumberFormats(private val nsLocale: NSLocale) : LocaleNumberFormats {

    override fun format(value: Double, grouping: Boolean, minFractionDigits: Int): String = requireNotNull(formatter(grouping, minFractionDigits).stringFromNumber(NSNumber(double = value))) {
        "NSNumberFormatter couldn't format $value"
    }

    override fun parse(text: String, grouping: Boolean): Double? = formatter(grouping, minFractionDigits = 0).numberFromString(text)?.doubleValue

    private fun formatter(grouping: Boolean, minFractionDigits: Int) = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        locale = nsLocale
        usesGroupingSeparator = grouping
        minimumFractionDigits = minFractionDigits.toULong()
        maximumFractionDigits = LocaleNumberFormats.MAX_FRACTION_DIGITS.toULong()
        roundingMode = NSNumberFormatterRoundHalfEven
        lenient = false
    }
}

/** The formats of the locale that is current now (design D2); iOS restarts the app when its language changes. */
internal actual fun currentLocaleNumberFormats(): LocaleNumberFormats = NSLocaleNumberFormats(NSLocale.currentLocale)
