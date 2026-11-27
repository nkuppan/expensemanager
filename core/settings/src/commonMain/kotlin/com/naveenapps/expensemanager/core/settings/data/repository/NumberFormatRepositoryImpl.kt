package com.naveenapps.expensemanager.core.settings.data.repository

import com.naveenapps.expensemanager.core.settings.domain.model.NumberFormatType
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatSettingRepository
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * A locale's number symbols, provided per platform (OpenSpec change
 * make-core-settings-multiplatform, design D1): `java.text.NumberFormat` on Android,
 * `NSNumberFormatter` on iOS. At most [MAX_FRACTION_DIGITS] decimals, half-even rounding.
 */
interface LocaleNumberFormats {
    /** [value] with at most two decimals and at least [minFractionDigits]; grouping separators only when [grouping]. */
    fun format(value: Double, grouping: Boolean, minFractionDigits: Int): String

    /** [text] read as a number in this locale, or null unless the whole string is a number. */
    fun parse(text: String, grouping: Boolean): Double?

    companion object {
        // Amounts were previously shown with a single decimal (12.75 → "12.8"). Two decimals
        // matches how amounts are entered and stored.
        const val MAX_FRACTION_DIGITS = 2
    }
}

/**
 * The app's amount formatting and parsing rules, shared by every platform; only [formats] (the
 * locale's symbols) is platform code.
 */
class NumberFormatRepositoryImpl(
    numberFormatSettingRepository: NumberFormatSettingRepository,
    private val formats: () -> LocaleNumberFormats,
    coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob()),
) : NumberFormatRepository {

    @Volatile
    private var numberFormatType: NumberFormatType = NumberFormatType.WITHOUT_ANY_SEPARATOR

    init {
        numberFormatSettingRepository.getNumberFormatType().onEach {
            numberFormatType = it
        }.launchIn(coroutineScope)
    }

    /**
     * Converts a Double into localized display format
     * Example: 1234.5 → "1.234,5" (DE, grouping) or "1234.5" (US, no grouping)
     */
    override fun formatForDisplay(value: Double): String = when (numberFormatType) {
        NumberFormatType.WITHOUT_ANY_SEPARATOR -> formats().format(value, grouping = false, minFractionDigits = 1)
        NumberFormatType.WITH_COMMA_SEPARATOR -> formats().format(value, grouping = true, minFractionDigits = 0)
    }

    /**
     * Normalises a user-entered, possibly localized string into the editing format
     * produced by [formatForEditing] (Double overload).
     */
    override fun formatForEditing(localizedValue: String): String {
        val parsed = parseToDouble(localizedValue)
        return parsed?.let { formatForEditing(it) } ?: localizedValue
    }

    /**
     * Formats a value for an editable text field: localized decimal separator, no grouping,
     * up to 2 decimals and never scientific notation, so [parseToDouble] reads back exactly
     * the same value. Example: 12.5 → "12.5" (US) / "12,5" (DE); 1.0E7 → "10000000".
     */
    override fun formatForEditing(value: Double): String = formats().format(value, grouping = false, minFractionDigits = 0)

    /**
     * Parses a user-entered amount. The whole string must be consumed — a partial parse
     * (e.g. "12.5" read as 12 by a German formatter) is rejected rather than silently
     * truncating the amount. Tries, in order:
     * 1. the locale's decimal format without grouping ("12,5" in DE, "12.5" in US),
     * 2. a plain '.' decimal ("12.5" typed on a keypad in any locale),
     * 3. the locale's grouped format ("1.234,5" in DE, "1,234.5" in US).
     */
    override fun parseToDouble(localizedValue: String): Double? {
        val text = localizedValue.trim()
        if (text.isEmpty()) return null
        val locale = formats()
        locale.parse(text, grouping = false)?.let { return it }
        text.toDoubleOrNull()?.takeIf { it.isFinite() && PLAIN_NUMBER.matches(text) }?.let { return it }
        return locale.parse(text, grouping = true)
    }

    private companion object {
        val PLAIN_NUMBER = Regex("^[+-]?\\d*\\.?\\d+$")
    }
}
