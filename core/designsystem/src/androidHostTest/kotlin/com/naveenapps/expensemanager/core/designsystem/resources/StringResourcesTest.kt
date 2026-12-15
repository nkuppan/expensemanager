package com.naveenapps.expensemanager.core.designsystem.resources

import java.io.File
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The design system's strings as Compose resources (OpenSpec change
 * make-designsystem-resources-multiplatform, design D3): every language has every string, the
 * two error texts moved to core:common in every language, and Android's escapes and arguments
 * come out the same through Res.
 */
@RunWith(RobolectricTestRunner::class)
class StringResourcesTest {

    private val nameRegex = Regex("""<string name="([^"]+)"""")

    private fun names(file: File): Set<String> = nameRegex.findAll(file.readText()).map { it.groupValues[1] }.toSet()

    private fun languageFolders(root: String): List<File> = File(root).listFiles { f -> f.isDirectory && f.name.startsWith("values") && File(f, "strings.xml").exists() }
        .orEmpty().sortedBy { it.name }

    @Test
    fun everyLanguageHasEveryString() {
        val folders = languageFolders("src/commonMain/composeResources")
        assertEquals(16, folders.size)
        val english = names(File("src/commonMain/composeResources/values/strings.xml"))
        assertEquals(61, english.size)
        folders.forEach { folder ->
            assertEquals(folder.name, english, names(File(folder, "strings.xml")))
        }
    }

    @Test
    fun theErrorTextsLiveInCoreCommonInEveryLanguage() {
        val folders = languageFolders("../common/src/main/res").filter { it.name != "values-night" }
        assertEquals(16, folders.size)
        folders.forEach { folder ->
            val strings = names(File(folder, "strings.xml"))
            assertEquals(folder.name, true, "error_save_failed" in strings && "error_delete_failed" in strings)
        }
        val designSystem = names(File("src/commonMain/composeResources/values/strings.xml"))
        assertEquals(false, "error_save_failed" in designSystem || "error_delete_failed" in designSystem)
    }

    @Test
    fun escapesAndArgumentsReadAsOnAndroid() = runBlocking {
        assertEquals(
            "Are you sure you want to delete this item? This can't be undone.",
            getString(Res.string.delete_item_message),
        )
        assertEquals("Remove Food", getString(Res.string.a11y_remove, "Food"))
        assertEquals("View All", getString(Res.string.view_all))
        assertEquals("Attachment 2 of 3", getString(Res.string.attachment_position, 2, 3))
    }
}
