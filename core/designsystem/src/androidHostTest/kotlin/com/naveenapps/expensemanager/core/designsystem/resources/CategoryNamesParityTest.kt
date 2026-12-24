package com.naveenapps.expensemanager.core.designsystem.resources

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Strings that now exist twice must stay identical in every language (OpenSpec change
 * move-remaining-designsystem-components-to-common, design D4): the built-in category names in
 * core:common (read outside Compose: notifications, export, the widget) and here (read by
 * `Category.displayName()`), and the selection sheets' strings in feature:account and
 * feature:category (their multi-select screens) and here. The only allowed difference is the
 * argument form: Compose resources take numbered arguments (`%1$s`) where Android had `%s`.
 */
class CategoryNamesParityTest {

    private val stringRegex = Regex("""<string name="([^"]+)">(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)

    private fun strings(file: File): Map<String, String> = stringRegex.findAll(file.readText()).associate { it.groupValues[1] to it.groupValues[2] }

    private val languages = File("src/commonMain/composeResources").listFiles { f -> f.isDirectory && f.name.startsWith("values") }
        .orEmpty().map { it.name }.sorted()

    private fun assertSame(androidRes: String, names: List<String>) {
        assertEquals(16, languages.size)
        languages.forEach { language ->
            val shared = strings(File("src/commonMain/composeResources/$language/strings.xml"))
            val android = strings(File("$androidRes/$language/strings.xml"))
            names.forEach { name ->
                assertEquals("$language $name", android.getValue(name).replace("%s", "%1\$s"), shared.getValue(name))
            }
        }
    }

    @Test
    fun categoryNamesMatchCoreCommon() = assertSame(
        "../common/src/main/res",
        listOf("clothing", "entertainment", "food", "health", "leisure", "shopping", "transportation", "utilities", "salary", "gift", "coupons")
            .map { "category_$it" },
    )

    @Test
    fun accountSheetStringsMatchFeatureAccount() = assertSame(
        "../../feature/account/src/commonMain/composeResources",
        listOf("select_account", "search_accounts", "available_limit"),
    )

    @Test
    fun categorySheetStringsMatchFeatureCategory() = assertSame(
        "../../feature/category/src/commonMain/composeResources",
        listOf("select_category", "search_categories"),
    )
}
