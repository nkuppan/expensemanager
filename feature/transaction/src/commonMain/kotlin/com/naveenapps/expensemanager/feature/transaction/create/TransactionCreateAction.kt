package com.naveenapps.expensemanager.feature.transaction.create

import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Instant

sealed class TransactionCreateAction {

    data object ClosePage : TransactionCreateAction()

    data object ConfirmDiscard : TransactionCreateAction()

    data object DismissDiscardDialog : TransactionCreateAction()

    data object ShowDeleteDialog : TransactionCreateAction()

    data object DismissDeleteDialog : TransactionCreateAction()

    data class OpenAccountCreate(val account: AccountUiModel?) : TransactionCreateAction()

    data class SelectAccount(val account: AccountUiModel) : TransactionCreateAction()

    data object DismissAccountSelection : TransactionCreateAction()

    data class ShowAccountSelection(val type: AccountSelection) : TransactionCreateAction()

    data class OpenCategoryCreate(val category: Category?) : TransactionCreateAction()

    data class SelectCategory(val category: Category) : TransactionCreateAction()

    data object DismissCategorySelection : TransactionCreateAction()

    data object ShowCategorySelection : TransactionCreateAction()

    data object Delete : TransactionCreateAction()

    data object Save : TransactionCreateAction()

    data class SetNumberPadValue(val amount: String?) : TransactionCreateAction()

    data object ShowNumberPad : TransactionCreateAction()

    data object DismissNumberPad : TransactionCreateAction()

    data class ChangeTransactionType(val type: TransactionType) : TransactionCreateAction()

    data class SelectDate(val date: Instant) : TransactionCreateAction()

    data object ShowDateSelection : TransactionCreateAction()

    data object DismissDateSelection : TransactionCreateAction()

    data object ShowTimeSelection : TransactionCreateAction()

    data object ShowAttachmentPicker : TransactionCreateAction()

    data object DismissAttachmentPicker : TransactionCreateAction()

    data class AttachmentPicked(val uri: String) : TransactionCreateAction()

    data class RemoveAttachment(val path: String) : TransactionCreateAction()

    /** Open the attachment at [index] full screen. */
    data class ViewAttachment(val index: Int) : TransactionCreateAction()

    data object CloseAttachmentViewer : TransactionCreateAction()

    data class SelectRepeat(val frequency: RecurringFrequency?) : TransactionCreateAction()

    /** Opens the rule ("series") this transaction was logged by. */
    data object OpenRecurringSeries : TransactionCreateAction()

    data class ApplyQuickPick(val pick: QuickPick) : TransactionCreateAction()

    /** The receipt scanner is about to open (the keypad closes first). */
    data object ReceiptScanRequested : TransactionCreateAction()

    data class ReceiptScanned(val uri: String) : TransactionCreateAction()

    /** The scanner couldn't start, e.g. no Google Play services on the device. */
    data object ReceiptScanFailed : TransactionCreateAction()

    /** Play services is downloading the scanner; it opens by itself when ready. */
    data object ReceiptScannerPreparing : TransactionCreateAction()

    /** Ask the gateway to rank categories for the note typed so far. */
    data object RequestAiCategorySuggestion : TransactionCreateAction()

    data class ApplyAiCategorySuggestion(val category: Category) : TransactionCreateAction()

    /** First-use disclosure: the user accepted sending a note to the AI gateway. */
    data object AcceptAiConsent : TransactionCreateAction()

    data object DismissAiConsentPrompt : TransactionCreateAction()

    /** Natural-language quick add: "today my expense cloth purchase amount 30000". */
    data object ShowAskAiSheet : TransactionCreateAction()

    data object DismissAskAiSheet : TransactionCreateAction()

    data class SetAskAiText(val text: String) : TransactionCreateAction()

    data object SubmitAskAiText : TransactionCreateAction()

    data object ApplyAiDraft : TransactionCreateAction()

    data object DismissAiDraft : TransactionCreateAction()

    /** First-open guide: the user picked Ask AI or manual entry. */
    data class SelectEntryMode(val mode: String) : TransactionCreateAction()

    data object DismissEntryGuide : TransactionCreateAction()

    data object ConsumeAskAiHighlight : TransactionCreateAction()
}
