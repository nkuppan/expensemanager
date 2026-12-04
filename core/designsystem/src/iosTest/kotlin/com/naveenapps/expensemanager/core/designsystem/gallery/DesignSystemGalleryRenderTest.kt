package com.naveenapps.expensemanager.core.designsystem.gallery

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
            ExpenseManagerTheme(isDarkTheme = isDarkTheme) { ComponentGallery(showIndeterminate = false) }
        }
        waitForIdle()
        assertTrue(back.isNotEmpty(), "a11y_back resolved to an empty string")
        onNodeWithText("Top bar", useUnmergedTree = true).assertExists()
        onAllNodesWithContentDescription(back, useUnmergedTree = true).onFirst().assertExists()
        onNodeWithTag(EMPTY_STATE_TAG).assertExists()
        onNodeWithText("No accounts yet", useUnmergedTree = true).assertExists()
    }
}
