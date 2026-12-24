package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.designsystem.ui.utils.ImagePickerActions
import com.naveenapps.expensemanager.core.designsystem.ui.utils.rememberPlatformImagePicker
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.feature.transaction.create.receipt.rememberPlatformReceiptScanner
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.attachments
import com.naveenapps.expensemanager.feature.transaction.resources.save
import com.naveenapps.expensemanager.feature.transaction.resources.scan_receipt
import kotlin.test.Test
import kotlin.test.assertNull
import org.jetbrains.compose.resources.stringResource

/**
 * The shared transaction form on the iOS simulator (OpenSpec change
 * make-transaction-form-multiplatform, task 4.2): it renders, and iOS offers neither receipt
 * scanning nor attachments, so the form hides both. Run with
 * `./gradlew :feature:transaction:iosSimulatorArm64Test`.
 */
@OptIn(ExperimentalTestApi::class)
class TransactionFormRenderTest {

    private val amountField = TextFieldValue(value = "", valueError = false, onValueChange = {})

    @Test
    fun formWithScanAndAttachmentsRenders() = runComposeUiTest {
        val texts = mutableMapOf<String, String>()
        setContent {
            texts["save"] = stringResource(Res.string.save)
            texts["scan"] = stringResource(Res.string.scan_receipt)
            texts["attachments"] = stringResource(Res.string.attachments)
            ExpenseManagerTheme(isDarkTheme = false) {
                TransactionCreateScreenContent(
                    state = getTransactionState(amountField, TransactionType.EXPENSE),
                    onAction = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText(texts.getValue("save"), useUnmergedTree = true).assertExists()
        // Scan receipt is a top-bar icon (move-transaction-form-scan-and-quick-picks).
        onNodeWithContentDescription(texts.getValue("scan"), useUnmergedTree = true).assertExists()
        onNodeWithText(texts.getValue("attachments"), ignoreCase = true, useUnmergedTree = true).assertExists()
    }

    @Test
    fun withoutPlatformScannerAndPickerBothHide() = runComposeUiTest {
        val texts = mutableMapOf<String, String>()
        setContent {
            texts["save"] = stringResource(Res.string.save)
            texts["scan"] = stringResource(Res.string.scan_receipt)
            texts["attachments"] = stringResource(Res.string.attachments)
            ExpenseManagerTheme(isDarkTheme = true) {
                TransactionCreateScreenContent(
                    state = getTransactionState(amountField, TransactionType.EXPENSE)
                        .copy(canScanReceipt = false, canAttach = false),
                    onAction = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText(texts.getValue("save"), useUnmergedTree = true).assertExists()
        onNodeWithContentDescription(texts.getValue("scan"), useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText(texts.getValue("attachments"), ignoreCase = true, useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun amountShowsTheCurrencySymbol() = runComposeUiTest {
        // match-transaction-form-to-board: the symbol sits in the amount field, before the amount.
        val filled = TextFieldValue(value = "640", valueError = false, onValueChange = {})
        setContent {
            ExpenseManagerTheme(isDarkTheme = false) {
                TransactionCreateScreenContent(
                    state = getTransactionState(filled, TransactionType.EXPENSE),
                    onAction = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText("$ ", useUnmergedTree = true).assertExists()
    }

    @Test
    fun iosHasNoReceiptScannerOrImagePicker() = runComposeUiTest {
        var scanner: (() -> Unit)? = {}
        var picker: ImagePickerActions? = ImagePickerActions({}, {})
        setContent {
            scanner = rememberPlatformReceiptScanner(onScanned = {}, onPreparing = {}, onFailed = {})
            picker = rememberPlatformImagePicker(createCaptureUri = { "" }, onImagePicked = {})
        }
        waitForIdle()
        assertNull(scanner)
        assertNull(picker)
    }
}
