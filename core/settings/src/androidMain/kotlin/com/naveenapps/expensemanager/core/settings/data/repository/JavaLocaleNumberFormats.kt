package com.naveenapps.expensemanager.core.settings.data.repository

import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatSettingRepository
import java.text.NumberFormat
import java.text.ParsePosition
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * [LocaleNumberFormats] for one [Locale] through `java.text.NumberFormat` (OpenSpec change
 * make-core-settings-multiplatform, design D1). Same settings as before the change.
 */
internal class JavaLocaleNumberFormats(private val locale: Locale) : LocaleNumberFormats {

    override fun format(value: Double, grouping: Boolean, minFractionDigits: Int): String = ApplicationNumberFormatter.get(locale, grouping, minFractionDigits).cloneFormat().format(value)

    override fun parse(text: String, grouping: Boolean): Double? {
        val format = ApplicationNumberFormatter.get(locale, grouping, minFractionDigits = 0).cloneFormat()
        val position = ParsePosition(0)
        val result = format.parse(text, position) ?: return null
        return if (position.index == text.length && position.errorIndex == -1) result.toDouble() else null
    }

    // NumberFormat is not thread-safe and the cached instances are shared app-wide.
    private fun NumberFormat.cloneFormat(): NumberFormat = clone() as NumberFormat
}

private val formatsByLocale = ConcurrentHashMap<Locale, JavaLocaleNumberFormats>()

/**
 * The formats of the locale that is current now, looked up on every call (design D2). An in-app
 * language switch (AppCompatDelegate.setApplicationLocales) updates the default locale when it
 * recreates the activity, so amounts follow the new language straight away; reading the locale
 * once at app start kept the old separators until a restart.
 */
internal actual fun currentLocaleNumberFormats(): LocaleNumberFormats = Locale.getDefault().let { locale ->
    formatsByLocale.computeIfAbsent(locale) { JavaLocaleNumberFormats(it) }
}

internal object ApplicationNumberFormatter {

    private data class Key(val locale: Locale, val grouping: Boolean, val minFractionDigits: Int)

    private val cache = ConcurrentHashMap<Key, NumberFormat>()

    fun get(locale: Locale, grouping: Boolean, minFractionDigits: Int): NumberFormat = cache.computeIfAbsent(Key(locale, grouping, minFractionDigits)) {
        NumberFormat.getNumberInstance(locale).apply {
            isGroupingUsed = grouping
            maximumFractionDigits = LocaleNumberFormats.MAX_FRACTION_DIGITS
            minimumFractionDigits = minFractionDigits
        }
    }
}

/**
 * The Android repository for one fixed [locale], with the parameters it had before it became
 * shared code (design D4), so existing callers and tests keep compiling.
 */
fun NumberFormatRepositoryImpl(
    locale: Locale = Locale.getDefault(),
    numberFormatSettingRepository: NumberFormatSettingRepository,
    coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob()),
): NumberFormatRepositoryImpl {
    val formats = JavaLocaleNumberFormats(locale)
    return NumberFormatRepositoryImpl(
        numberFormatSettingRepository = numberFormatSettingRepository,
        formats = { formats },
        coroutineScope = coroutineScope,
    )
}
