package com.naveenapps.expensemanager.core.notification

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import org.junit.Test

/**
 * The notification texts exist twice while Android's workers read Android resources (OpenSpec
 * change add-ios-notifications, task 1.1): src/androidMain/res and the shared composeResources
 * that iOS reads. They must say the same thing in every language: Android's `\'` escapes and
 * `%s`/`%d` become a plain apostrophe and numbered `%1$s`/`%1$d` in Compose resources.
 */
class NotificationStringsParityTest {

    private val entry = Regex("""<(string|item)\s+(?:name|quantity)="([^"]+)"[^>]*>(.*?)</\1>""", RegexOption.DOT_MATCHES_ALL)
    private val pluralsBlock = Regex("""<plurals\s+name="([^"]+)"[^>]*>(.*?)</plurals>""", RegexOption.DOT_MATCHES_ALL)

    private fun entries(file: File): Map<String, String> {
        val text = file.readText()
        val plurals = pluralsBlock.findAll(text).flatMap { block ->
            entry.findAll(block.groupValues[2]).map { "${block.groupValues[1]}#${it.groupValues[2]}" to it.groupValues[3].trim() }
        }
        val strings = entry.findAll(pluralsBlock.replace(text, ""))
            .filter { it.groupValues[1] == "string" }
            .map { it.groupValues[2] to it.groupValues[3].trim() }
        return (strings + plurals).toMap()
    }

    private fun normalize(android: String): String {
        var index = 0
        val numbered = if (android.contains('$')) {
            android
        } else {
            Regex("%([sd])").replace(android) { "%${++index}\$${it.groupValues[1]}" }
        }
        return numbered.replace("\\'", "'").replace("\\@", "@")
    }

    @Test
    fun sharedCopiesMatchAndroidInEveryLanguage() {
        val languages = File("src/androidMain/res").listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty()
            .filter { File(it, "strings.xml").exists() }
        assertThat(languages).isNotEmpty()
        languages.forEach { dir ->
            val android = entries(File(dir, "strings.xml")).mapValues { normalize(it.value) }
            val shared = entries(File("src/commonMain/composeResources/${dir.name}/strings.xml"))
            assertWithMessage(dir.name).that(shared).containsExactlyEntriesIn(android)
        }
    }
}
