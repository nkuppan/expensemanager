package com.naveenapps.expensemanager.feature.export

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import org.junit.Test

/**
 * The export report's labels exist twice (OpenSpec change add-ios-export): core:data's Android
 * strings, which Android's exporter reads, and feature:export's Compose resources, which iOS reads.
 * They must say the same in every language (Compose resources take a plain apostrophe).
 */
class ExportLabelsParityTest {
    private val names = listOf(
        "exported_on", "total_transactions", "total_income", "total_expense", "net_balance", "date", "time",
        "transaction_type", "category", "category_type", "from_account", "account_type", "to_account", "amount", "notes",
        "tags",
    )

    private fun strings(file: File): Map<String, String> = Regex("""<string name="([a-z_]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
        .findAll(file.readText()).associate { it.groupValues[1] to it.groupValues[2].trim() }

    @Test
    fun sharedLabelsMatchCoreDataInEveryLanguage() {
        val androidRes = File("../../core/data/src/androidMain/res")
        val languages = androidRes.listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty()
        assertThat(languages).isNotEmpty()
        languages.forEach { dir ->
            val android = strings(File(dir, "strings.xml"))
            val shared = strings(File("src/commonMain/composeResources/${dir.name}/strings.xml"))
            names.forEach { name ->
                assertWithMessage("${dir.name} $name")
                    .that(shared["export_label_$name"])
                    .isEqualTo(android.getValue(name).replace("\\'", "'").replace("\\\"", "\""))
            }
        }
    }
}
