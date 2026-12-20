package com.naveenapps.expensemanager.core.data.repository.ai

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire format of the SpendWise AI gateway. Kept separate from the domain models on purpose. */
internal const val AI_SCHEMA_VERSION = 1

@Serializable
internal data class AiEnvelopeDto(
    @SerialName("schema_version") val schemaVersion: Int = AI_SCHEMA_VERSION,
    val insights: List<AiInsightDto>? = null,
    val narrative: String? = null,
    val advice: AiAdviceDto? = null,
    val reply: AiChatReplyDto? = null,
    val suggestions: List<AiSuggestionDto>? = null,
    val draft: AiDraftDto? = null,
    val drivers: List<AiDriverDto>? = null,
    @SerialName("generated_at") val generatedAt: Long = 0L,
)

@Serializable
internal data class AiSuggestionDto(
    @SerialName("category_id") val categoryId: String,
    val confidence: Double = 0.0,
)

@Serializable
internal data class AiInsightDto(
    val kind: String,
    @SerialName("category_id") val categoryId: String? = null,
    val direction: String? = null,
    @SerialName("magnitude_bucket") val magnitudeBucket: String? = null,
    val narrative: String? = null,
)

@Serializable
internal data class AiAdviceDto(
    val kind: String,
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("limit_bucket") val limitBucket: String? = null,
    @SerialName("rationale_key") val rationaleKey: String? = null,
    val narrative: String? = null,
)

@Serializable
internal data class AiChatReplyDto(
    val text: String,
    val actions: List<AiActionDto>? = null,
)

@Serializable
internal data class AiActionDto(
    val type: String,
    @SerialName("target_id") val targetId: String? = null,
)

@Serializable
internal data class AiDriverDto(
    @SerialName("category_id") val categoryId: String,
    val direction: String? = null,
    val narrative: String? = null,
)

@Serializable
internal data class AiDraftDto(
    val type: String? = null,
    val amount: Double? = null,
    @SerialName("category_name") val categoryName: String? = null,
    @SerialName("category_key") val categoryKey: String? = null,
    @SerialName("day_offset") val dayOffset: Int? = null,
    val notes: String? = null,
)

@Serializable
internal data class AiSessionDto(
    val token: String,
    @SerialName("expires_in") val expiresIn: Long = 0L,
)
