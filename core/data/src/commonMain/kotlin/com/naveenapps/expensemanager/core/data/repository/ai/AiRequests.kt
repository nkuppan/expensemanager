package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.model.ai.AiAnalysisInput
import com.naveenapps.expensemanager.core.model.ai.AiBudgetInput
import com.naveenapps.expensemanager.core.model.ai.AiCategorizationInput
import com.naveenapps.expensemanager.core.model.ai.AiCategoryShare
import com.naveenapps.expensemanager.core.model.ai.AiChatInput
import com.naveenapps.expensemanager.core.model.ai.AiDraftInput
import com.naveenapps.expensemanager.core.model.ai.AiPredictionInput
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Outbound payloads. Nothing here carries an account number, a full transaction, or a provider
 * credential. Amounts are bucketed by the caller; categorization sends only a truncated note.
 */
@Serializable
internal data class CategoryRequest(
    val type: String,
    val note: String?,
    val categories: List<CategoryOptionDto>,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class CategoryOptionDto(val id: String, val name: String)

@Serializable
internal data class AnalysisRequest(
    @SerialName("period_key") val periodKey: String,
    @SerialName("category_shares") val categoryShares: List<ShareDto>,
    @SerialName("total_expense_bucket") val totalExpenseBucket: String,
    @SerialName("savings_rate_bucket") val savingsRateBucket: String,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class BudgetRequest(
    @SerialName("budget_id") val budgetId: String,
    @SerialName("period_key") val periodKey: String,
    @SerialName("utilization_bucket") val utilizationBucket: String,
    @SerialName("days_left_bucket") val daysLeftBucket: String,
    @SerialName("category_shares") val categoryShares: List<ShareDto>,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class ShareDto(
    @SerialName("category_id") val categoryId: String,
    @SerialName("share_bucket") val shareBucket: String,
)

@Serializable
internal data class ChatRequest(
    val message: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("context_summary") val contextSummary: String,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class PredictionRequest(
    @SerialName("month_buckets") val monthBuckets: List<MonthBucketDto>,
    @SerialName("category_ids") val categoryIds: List<String>,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class MonthBucketDto(
    @SerialName("month_key") val monthKey: String,
    @SerialName("amount_bucket") val amountBucket: String,
)

@Serializable
internal data class DraftRequest(
    val text: String,
    val categories: List<CategoryOptionDto>,
    @SerialName("currency_code") val currencyCode: String,
    val locale: String,
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
)

@Serializable
internal data class SessionRequest(
    @SerialName("install_id") val installId: String,
)

internal fun AiCategorizationInput.toRequest() = CategoryRequest(
    type = type,
    note = note?.take(MAX_NOTE_LENGTH)?.trim()?.takeIf { it.isNotEmpty() },
    categories = categories.map { CategoryOptionDto(it.id, it.name) },
    locale = locale,
)

internal fun AiAnalysisInput.toRequest() = AnalysisRequest(
    periodKey = periodKey,
    categoryShares = categoryShares.toDto(),
    totalExpenseBucket = totalExpenseBucket,
    savingsRateBucket = savingsRateBucket,
    locale = locale,
)

internal fun AiBudgetInput.toRequest() = BudgetRequest(
    budgetId = budgetId,
    periodKey = periodKey,
    utilizationBucket = utilizationBucket,
    daysLeftBucket = daysLeftBucket,
    categoryShares = categoryShares.toDto(),
    locale = locale,
)

internal fun AiChatInput.toRequest() = ChatRequest(
    message = message.take(MAX_MESSAGE_LENGTH),
    conversationId = conversationId,
    contextSummary = contextSummary.take(MAX_CONTEXT_LENGTH),
    locale = locale,
)

internal fun AiDraftInput.toRequest() = DraftRequest(
    text = text.take(MAX_MESSAGE_LENGTH),
    categories = categories.map { CategoryOptionDto(it.id, it.name) },
    currencyCode = currencyCode,
    locale = locale,
)

internal fun AiPredictionInput.toRequest() = PredictionRequest(
    monthBuckets = monthBuckets.map { MonthBucketDto(it.monthKey, it.amountBucket) },
    categoryIds = categoryIds,
    locale = locale,
)

private fun List<AiCategoryShare>.toDto() = map { ShareDto(it.categoryId, it.shareBucket) }

private const val MAX_NOTE_LENGTH = 80
private const val MAX_MESSAGE_LENGTH = 500
private const val MAX_CONTEXT_LENGTH = 400
