package com.naveenapps.expensemanager.core.designsystem.gallery

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.naveenapps.expensemanager.core.designsystem.em.EMPTY_STATE_TAG
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.a11y_back
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.stringResource

/**
 * Renders the design-system galleries on the iOS simulator, light and dark, so a missing font,
 * icon or string, or a crash in an iOS code path, fails the build (OpenSpec change
 * move-designsystem-components-to-common, design D6). Android's equivalent is the screenshot tests.
 * Run with `./gradlew :core:designsystem:iosSimulatorArm64Test`.
 */
@OptIn(ExperimentalTestApi::class)
class DesignSystemGalleryRenderTest {

    @Test
    fun tokenGalleryLight() = tokenGallery(isDarkTheme = false)

    @Test
    fun tokenGalleryDark() = tokenGallery(isDarkTheme = true)

    @Test
    fun componentGalleryLight() = componentGallery(isDarkTheme = false)

    @Test
    fun componentGalleryDark() = componentGallery(isDarkTheme = true)

    private fun tokenGallery(isDarkTheme: Boolean) = runComposeUiTest {
        setContent {
            ExpenseManagerTheme(isDarkTheme = isDarkTheme) { TokenGallery() }
        }
        onNodeWithText("Typography", ignoreCase = true, useUnmergedTree = true).assertExists()
        onNodeWithText("screenTitle", useUnmergedTree = true).assertExists()
        onNodeWithText("amountLarge 1,234.50", useUnmergedTree = true).assertExists()
    }

    private fun componentGallery(isDarkTheme: Boolean) = runComposeUiTest {
        var back = ""
        setContent {
            // Read through Res, as EmTopBar does: proves the strings are bundled for iOS.
            back = stringResource(Res.string.a11y_back)
            // Scrollable, so every block lays out at full height as on the screenshot test's tall
            // device: in the shorter test window the selection sheets near the bottom would get
            // no height left, and their lazy lists would create no rows.
            ExpenseManagerTheme(isDarkTheme = isDarkTheme) {
                ComponentGallery(modifier = Modifier.verticalScroll(rememberScrollState()), showIndeterminate = false)
            }
        }
        waitForIdle()
        assertTrue(back.isNotEmpty(), "a11y_back resolved to an empty string")
        onNodeWithText("Top bar", useUnmergedTree = true).assertExists()
        onAllNodesWithContentDescription(back, useUnmergedTree = true).onFirst().assertExists()
        onNodeWithTag(EMPTY_STATE_TAG).assertExists()
        onNodeWithText("No accounts yet", useUnmergedTree = true).assertExists()
        // The shared selection sheets (OpenSpec change move-remaining-designsystem-components-to-common).
        // Section headers are Overline text, which EmText upper-cases ("SELECT ACCOUNT").
        onNodeWithText("Select Account", ignoreCase = true, useUnmergedTree = true).assertExists()
        onNodeWithText("Select Category", ignoreCase = true, useUnmergedTree = true).assertExists()
        onNodeWithText("Credit Card", useUnmergedTree = true).assertExists()
        // Stored as "Seeded food" with the built-in key "food": shown by its shared translated name.
        onNodeWithText("Food", useUnmergedTree = true).assertExists()
        onNodeWithText("Seeded food", useUnmergedTree = true).assertDoesNotExist()
    }
}
