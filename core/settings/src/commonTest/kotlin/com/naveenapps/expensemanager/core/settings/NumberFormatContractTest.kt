package com.naveenapps.expensemanager.core.settings

import com.naveenapps.expensemanager.core.settings.data.repository.LocaleNumberFormats
import com.naveenapps.expensemanager.core.settings.data.repository.NumberFormatRepositoryImpl
import com.naveenapps.expensemanager.core.settings.domain.model.NumberFormatType
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatSettingRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.formatRateForEditing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** The platform's number symbols for a BCP 47 [tag] (java.text on the JVM, NSNumberFormatter on iOS). */
expect fun localeFormatsFor(tag: String): LocaleNumberFormats

/**
 * The amount formatting and parsing contract, on the JVM and the iOS simulator (OpenSpec change
 * make-core-settings-multiplatform, design D5). The cases are the ones core:data's
 * NumberFormatRepositoryImplTest pinned; exact strings only where both platforms agree, round
 * trips everywhere.
 */
class NumberFormatContractTest {

    private class FakeNumberFormatSettingRepository(type: NumberFormatType) : NumberFormatSettingRepository {
        val flow = MutableStateFlow(type)

        override fun getNumberFormatType(): Flow<NumberFormatType> = flow

        override suspend fun saveNumberFormatType(numberFormatType: NumberFormatType) {
            flow.value = numberFormatType
        }
    }

    private fun repository(
        tag: String,
        type: NumberFormatType = NumberFormatType.WITHOUT_ANY_SEPARATOR,
    ): NumberFormatRepositoryImpl {
        val formats = localeFormatsFor(tag)
        return repository({ formats }, type)
    }

    private fun repository(formats: () -> LocaleNumberFormats, type: NumberFormatType) = NumberFormatRepositoryImpl(
        numberFormatSettingRepository = FakeNumberFormatSettingRepository(type),
        formats = formats,
        coroutineScope = CoroutineScope(Dispatchers.Unconfined),
    )

    private val locales = listOf("en-US", "de-DE", "fr-FR", "hi-IN", "ar")
    private val values = listOf(0.0, 12.5, 12.75, 1234.5, 99999.99, 10_000_000.0, 123_456_789.12, -42.1)

    @Test
    fun editingValueRoundTripsForAllLocalesAndFormatTypes() {
        locales.forEach { tag ->
            NumberFormatType.entries.forEach { type ->
                val repository = repository(tag, type)
                values.forEach { value ->
                    val edited = repository.formatForEditing(value)
                    val parsed = assertNotNull(repository.parseToDouble(edited), "$tag/$type: '$edited'")
                    assertEquals(value, parsed, 0.0001, "$tag/$type: '$edited'")
                }
            }
        }
    }

    @Test
    fun exchangeRatesKeepEveryDigitInAllLocales() {
        val rates = listOf(138.0, 1.0834, 0.1, 1.0 / 140, 0.000071, 13_875.5, 12_345_678.9)
        locales.forEach { tag ->
            NumberFormatType.entries.forEach { type ->
                val repository = repository(tag, type)
                rates.forEach { rate ->
                    val edited = repository.formatRateForEditing(rate)
                    assertEquals(rate, repository.parseToDouble(edited), "$tag/$type: '$edited'")
                }
            }
        }
        assertEquals("0.000071", repository("en-US").formatRateForEditing(0.000071))
        assertEquals("138", repository("en-US").formatRateForEditing(138.0))
        assertEquals("1,0834", repository("de-DE").formatRateForEditing(1.0834))
    }

    @Test
    fun editingFormatNeverUsesScientificNotation() {
        assertEquals("10000000", repository("en-US").formatForEditing(10_000_000.0))
        assertEquals("12.5", repository("en-US").formatForEditing(12.5))
        assertEquals("12,5", repository("de-DE").formatForEditing(12.5))
    }

    @Test
    fun parsesDotDecimalInCommaDecimalLocale() {
        // Previously "12.5" in German was read as 12 (or 125 with grouping enabled).
        assertEquals(12.5, repository("de-DE").parseToDouble("12.5"))
        assertEquals(12.5, repository("de-DE", NumberFormatType.WITH_COMMA_SEPARATOR).parseToDouble("12.5"))
    }

    @Test
    fun parsesLocalizedAndGroupedValues() {
        assertEquals(12.5, repository("de-DE").parseToDouble("12,5"))
        assertEquals(1234.5, repository("de-DE").parseToDouble("1.234,5"))
        assertEquals(1234.5, repository("en-US").parseToDouble("1,234.5"))
        assertEquals(42.0, repository("en-US").parseToDouble(" 42 "))
    }

    @Test
    fun rejectsInvalidInput() {
        val repository = repository("en-US")
        assertNull(repository.parseToDouble(""))
        assertNull(repository.parseToDouble("abc"))
        assertNull(repository.parseToDouble("12abc"))
    }

    @Test
    fun displayShowsTwoDecimals() {
        assertEquals("12.75", repository("en-US").formatForDisplay(12.75))
        assertEquals("1,234.56", repository("en-US", NumberFormatType.WITH_COMMA_SEPARATOR).formatForDisplay(1234.56))
    }

    @Test
    fun aLocaleChangeAppliesToTheNextCall() {
        var tag = "en-US"
        val repository = repository({ localeFormatsFor(tag) }, NumberFormatType.WITH_COMMA_SEPARATOR)
        assertEquals("1,234.5", repository.formatForDisplay(1234.5))

        tag = "de-DE"

        assertEquals("1.234,5", repository.formatForDisplay(1234.5))
        assertEquals(12.5, repository.parseToDouble("12,5"))
    }
}
