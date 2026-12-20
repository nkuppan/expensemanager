package com.naveenapps.expensemanager.core.model.ai

/**
 * SpendWise AI contract types shared by every platform.
 *
 * These are plain Kotlin values: no Android/JVM APIs, no serialization annotations (the wire
 * DTOs live in core:data). Nothing here holds an AI provider credential or a prompt. The LLM's
 * output is reduced to ids, enums and optional display-only text; every money value is computed
 * by deterministic code in core:domain, never trusted from the model.
 */

data class AiCategoryOption(val id: String, val name: String)

data class AiCategorySuggestion(
    val categoryId: String,
    val confidence: Float,
)

enum class AiDirection { UP, DOWN, NEUTRAL }

enum class AiInsightKind {
    SPENDING_TREND,
    CATEGORY_SPIKE,
    SAVINGS_RATE,
    UNUSUAL_EXPENSE,
}

data class AiInsight(
    val kind: AiInsightKind,
    val categoryId: String? = null,
    val direction: AiDirection = AiDirection.NEUTRAL,
    val magnitudeBucket: String? = null,
    /** Display-only flavour text from the gateway. Never parsed for numbers. */
    val narrative: String? = null,
)

data class AiAnalysisPayload(
    val insights: List<AiInsight>,
    val narrative: String?,
    val generatedAt: Long,
)

enum class AiAdviceKind { MAINTAIN, INCREASE, DECREASE, REVIEW }

data class AiBudgetAdvice(
    val budgetId: String,
    val kind: AiAdviceKind,
    val categoryId: String? = null,
    val limitBucket: String? = null,
    val rationaleKey: String? = null,
    val narrative: String? = null,
    val generatedAt: Long = 0L,
)

data class AiChatMessage(val id: String, val role: AiChatRole, val text: String)

enum class AiChatRole { USER, ASSISTANT }

data class AiChatSuggestedAction(val type: String, val targetId: String? = null)

data class AiChatReply(
    val text: String,
    val actions: List<AiChatSuggestedAction> = emptyList(),
    val generatedAt: Long = 0L,
)

data class AiMonthBucket(val monthKey: String, val amountBucket: String)

data class AiCategoryShare(val categoryId: String, val shareBucket: String)

data class AiCategorizationInput(
    val type: String,
    val note: String?,
    val categories: List<AiCategoryOption>,
    val locale: String,
)

data class AiAnalysisInput(
    val periodKey: String,
    val categoryShares: List<AiCategoryShare>,
    val totalExpenseBucket: String,
    val savingsRateBucket: String,
    val locale: String,
)

data class AiBudgetInput(
    val budgetId: String,
    val periodKey: String,
    val utilizationBucket: String,
    val daysLeftBucket: String,
    val categoryShares: List<AiCategoryShare>,
    val locale: String,
)

data class AiChatInput(
    val message: String,
    val conversationId: String,
    val contextSummary: String,
    val locale: String,
)

data class AiPredictionInput(
    val monthBuckets: List<AiMonthBucket>,
    val categoryIds: List<String>,
    val locale: String,
)

data class AiPredictionDriver(
    val categoryId: String,
    val direction: AiDirection,
    val narrative: String? = null,
)

data class AiPredictionNarrative(
    val drivers: List<AiPredictionDriver>,
    val narrative: String?,
    val generatedAt: Long = 0L,
)
