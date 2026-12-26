package com.naveenapps.expensemanager.core.designsystem.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.cancel
import com.naveenapps.expensemanager.core.designsystem.resources.select
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.AppDatePickerDialog
import com.naveenapps.expensemanager.core.designsystem.ui.components.AppTimePickerDialog
import com.naveenapps.expensemanager.core.designsystem.ui.utils.ImagePickerActions
import com.naveenapps.expensemanager.core.designsystem.ui.utils.rememberPlatformImagePicker
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/**
 * The pieces that can't sit in the scrolling ComponentGallery (OpenSpec change
 * move-remaining-designsystem-components-to-common, group 6): the date and time pickers open in a
 * dialog of their own, and the image-picker hook must report "none" on iOS so shared screens hide
 * their photo options. Run with `./gradlew :core:designsystem:iosSimulatorArm64Test`.
 */
@OptIn(ExperimentalTestApi::class)
class PlatformPiecesRenderTest {

    @Test
    fun datePickerRenders() = runComposeUiTest {
        var select = ""
        var cancel = ""
        setContent {
            select = stringResource(Res.string.select)
            cancel = stringResource(Res.string.cancel)
            ExpenseManagerTheme(isDarkTheme = false) {
                AppDatePickerDialog(
                    selectedDate = Instant.parse("2026-12-14T10:00:00Z"),
                    onDateSelected = {},
                    onDismiss = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText(select, useUnmergedTree = true).assertExists()
        onNodeWithText(cancel, useUnmergedTree = true).assertExists()
    }

    @Test
    fun timePickerRenders() = runComposeUiTest {
        var select = ""
        setContent {
            select = stringResource(Res.string.select)
            ExpenseManagerTheme(isDarkTheme = true) {
                AppTimePickerDialog(
                    reminderTimeState = Triple(21, 0, false),
                    onTimeSelected = {},
                    onDismiss = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText(select, useUnmergedTree = true).assertExists()
    }

    @Test
    fun theImagePickerIsOfferedOnIos() = runComposeUiTest {
        // Photos on iOS since OpenSpec change add-ios-photos (shared screens show the options).
        var picker: ImagePickerActions? = null
        setContent {
            picker = rememberPlatformImagePicker(createCaptureUri = { "" }, onImagePicked = {})
        }
        waitForIdle()
        assertNotNull(picker)
    }
}
