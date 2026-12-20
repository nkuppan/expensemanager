package com.naveenapps.expensemanager.core.model.ai

/**
 * What the LLM extracted from a sentence — not what the app will save. The model never computes
 * money or dates: [amount] is a number found in the sentence and [dayOffset] is a relative day
 * (0 = today, -1 = yesterday). Every field is validated and resolved to local data in core:domain
 * before the UI shows a preview.
 */
data class AiTransactionDraft(
    val type: String? = null,
    val amount: Double? = null,
    val categoryName: String? = null,
    val categoryKey: String? = null,
    val dayOffset: Int? = null,
    val notes: String? = null,
)

data class AiDraftInput(
    val text: String,
    val categories: List<AiCategoryOption>,
    val currencyCode: String,
    val locale: String,
)

/** A validated draft ready for the form; [category] is null when no local category matched. */
data class ResolvedAiDraft(
    val type: com.naveenapps.expensemanager.core.model.TransactionType,
    val amount: Double,
    val category: com.naveenapps.expensemanager.core.model.Category?,
    val date: kotlin.time.Instant,
    val notes: String,
)
