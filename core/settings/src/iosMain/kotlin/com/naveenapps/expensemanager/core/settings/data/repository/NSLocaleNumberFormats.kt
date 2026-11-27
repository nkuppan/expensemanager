package com.naveenapps.expensemanager.core.settings.data.repository

import com.naveenapps.expensemanager.core.datastore.createDataStore
import com.naveenapps.expensemanager.core.settings.data.datastore.NumberFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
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
internal fun currentLocaleNumberFormats(): LocaleNumberFormats = NSLocaleNumberFormats(NSLocale.currentLocale)

/**
 * The iOS number formatting: the setting from `<Application Support>/datastore/
 * expense_manager_settings.preferences_pb` (the same file name as Android, design D6) and the
 * current locale's symbols. DataStore needs one instance per file, so call this once and keep
 * the result (Koin, later in Phase 2).
 */
fun createNumberFormatRepository(): NumberFormatRepository = NumberFormatRepositoryImpl(
    numberFormatSettingRepository = NumberFormatSettingRepositoryImpl(
        numberFormatSettingsDatastore = NumberFormatSettingsDatastore(createDataStore("expense_manager_settings")),
    ),
    formats = ::currentLocaleNumberFormats,
)
