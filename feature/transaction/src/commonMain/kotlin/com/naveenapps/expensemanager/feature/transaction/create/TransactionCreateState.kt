package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Instant

@Stable
data class TransactionCreateState(
    val amount: TextFieldValue<String>,
    val notes: TextFieldValue<String>,
    val dateTime: Instant,
    val transactionType: TransactionType,
    val currency: Currency,
    val selectedCategory: Category,
    val selectedFromAccount: AccountUiModel,
    val selectedToAccount: AccountUiModel,
    val accounts: List<AccountUiModel>,
    val categories: List<Category>,
    val accountSelection: AccountSelection,
    val showDeleteDialog: Boolean,
    val showDeleteButton: Boolean,
    val showNumberPad: Boolean,
    // Current amount as a number, pre-filled into the keypad when it opens (null = empty).
    val numberPadInitialAmount: Double? = null,
    val showCategorySelection: Boolean,
    val showAccountSelection: Boolean,
    val showDateSelection: Boolean,
    val showTimeSelection: Boolean,
    val attachments: List<String> = emptyList(),
    val showAttachmentPicker: Boolean = false,
    /** Index in [attachments] open in the full-screen viewer; null = viewer closed. */
    val viewingAttachmentIndex: Int? = null,
    /** Repeat rule for a new transaction; null = doesn't repeat. */
    val repeat: RecurringFrequency? = null,
    /** Only new transactions can be made recurring; editing one never changes a rule. */
    val canRepeat: Boolean = true,
    /** Set when editing a transaction a recurring rule logged and that rule still exists. */
    val recurringRuleId: String? = null,
    /** "Discard changes?" confirmation, shown when leaving a form with unsaved edits. */
    val showDiscardDialog: Boolean = false,
    /** Frequent entries offered as one-tap chips; only for a new transaction. */
    val quickPicks: List<QuickPick> = emptyList(),
    /** Only a new transaction can be filled from a scanned receipt. */
    val canScanReceipt: Boolean = true,
    /** False where the platform has no image picker (iOS for now): the attachments row hides. */
    val canAttach: Boolean = true,
    /** A shared or scanned receipt is being read (on-device text recognition). */
    val isReadingReceipt: Boolean = false,
    /** Categories used before for the receipt's payee, most used first; shown as chips. */
    val suggestedCategories: List<Category> = emptyList(),
    /** AI-ranked categories for the current note; merged with [suggestedCategories] when shown. */
    val aiCategorySuggestions: List<Category> = emptyList(),
    val isSuggestingCategory: Boolean = false,
    /** Shown once before the first transmission of data to the AI gateway. */
    val showAiConsentPrompt: Boolean = false,
    val aiConsentContext: AiConsentContext = AiConsentContext.CATEGORY,
    /** "Ask AI" sheet: a sentence is turned into a transaction draft. */
    val showAskAiSheet: Boolean = false,
    val askAiText: String = "",
    val isParsingAiDraft: Boolean = false,
    val aiDraft: com.naveenapps.expensemanager.core.model.ai.ResolvedAiDraft? = null,
    /** The draft came from the on-device parser because the gateway was unavailable. */
    val aiDraftIsOffline: Boolean = false,
    /** First-open guide: null entry mode means the user hasn't chosen yet. */
    val showEntryGuide: Boolean = false,
    val entryMode: String? = null,
    val highlightAskAi: Boolean = false,
)

enum class AiConsentContext { CATEGORY, QUICK_ADD }

enum class AccountSelection {
    FROM_ACCOUNT,
    TO_ACCOUNT,
}

data class TransactionCreateInitSetupState(
    val isCategorySyncCompleted: Boolean,
    val isAccountSyncCompleted: Boolean,
)
