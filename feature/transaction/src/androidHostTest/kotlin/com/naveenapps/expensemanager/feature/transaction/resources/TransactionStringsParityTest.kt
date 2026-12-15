package com.naveenapps.expensemanager.feature.transaction.resources

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The two error texts exist twice (OpenSpec change make-transaction-form-multiplatform, design D2):
 * in core:common (Android-only screens) and here (the shared form). They must stay identical in
 * every language; the only allowed difference is Android's `\'` escape, which Compose resources
 * don't use.
 */
class TransactionStringsParityTest {

    private val stringRegex = Regex("""<string name="([^"]+)">(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)

    private fun strings(file: File): Map<String, String> = stringRegex.findAll(file.readText()).associate { it.groupValues[1] to it.groupValues[2] }

    @Test
    fun errorTextsMatchCoreCommon() {
        val languages = File("src/commonMain/composeResources").listFiles { f -> f.isDirectory && f.name.startsWith("values") }
            .orEmpty().map { it.name }.sorted()
        assertEquals(16, languages.size)
        languages.forEach { language ->
            val shared = strings(File("src/commonMain/composeResources/$language/strings.xml"))
            val android = strings(File("../../core/common/src/main/res/$language/strings.xml"))
            listOf("error_save_failed", "error_delete_failed").forEach { name ->
                assertEquals("$language $name", android.getValue(name).replace("\\'", "'"), shared.getValue(name))
            }
        }
    }
}
