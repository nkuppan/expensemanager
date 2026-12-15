package com.naveenapps.expensemanager.feature.transaction.resources

import java.io.File
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * feature:transaction's strings as Compose resources (OpenSpec change
 * make-transaction-form-multiplatform, design D2): every language has every string, and Android's
 * escapes, arguments and plurals read the same through Res.
 */
@RunWith(RobolectricTestRunner::class)
class TransactionStringsTest {

    private val nameRegex = Regex("""<(?:string|plurals) name="([^"]+)"""")

    private fun names(file: File): Set<String> = nameRegex.findAll(file.readText()).map { it.groupValues[1] }.toSet()

    private val folders = File("src/commonMain/composeResources").listFiles { f -> f.isDirectory && f.name.startsWith("values") }
        .orEmpty().sortedBy { it.name }

    @Test
    fun everyLanguageHasEveryString() {
        assertEquals(16, folders.size)
        val english = names(File("src/commonMain/composeResources/values/strings.xml"))
        // 116 translated strings and plurals, the untranslated range separator, the two error copies.
        assertEquals(119, english.size)
        folders.forEach { folder ->
            assertEquals(folder.name, english - "amount_filter_between", names(File(folder, "strings.xml")) - "amount_filter_between")
        }
    }

    @Test
    fun escapesArgumentsAndPluralsReadAsOnAndroid() = runBlocking {
        assertEquals(
            "No transactions available for the selected period.\nTap + button to note your transactions",
            getString(Res.string.no_transactions_available),
        )
        assertEquals("Next copy is logged on 3 Jan 2027", getString(Res.string.repeat_next, "3 Jan 2027"))
        assertEquals("10 – 20", getString(Res.string.amount_filter_between, "10", "20"))
        assertEquals("1 result", getPluralString(Res.plurals.search_result_count, 1, 1))
        assertEquals("2 results", getPluralString(Res.plurals.search_result_count, 2, 2))
        assertEquals("Couldn't save. Please try again.", getString(Res.string.error_save_failed))
    }
}
