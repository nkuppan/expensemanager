package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.model.ai.AiAdviceKind
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisPayload
import com.naveenapps.expensemanager.core.model.ai.AiBudgetAdvice
import com.naveenapps.expensemanager.core.model.ai.AiCategorySuggestion
import com.naveenapps.expensemanager.core.model.ai.AiChatReply
import com.naveenapps.expensemanager.core.model.ai.AiChatSuggestedAction
import com.naveenapps.expensemanager.core.model.ai.AiDirection
import com.naveenapps.expensemanager.core.model.ai.AiInsight
import com.naveenapps.expensemanager.core.model.ai.AiInsightKind
import com.naveenapps.expensemanager.core.model.ai.AiPredictionDriver
import com.naveenapps.expensemanager.core.model.ai.AiPredictionNarrative
import com.naveenapps.expensemanager.core.model.ai.AiTransactionDraft
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import kotlinx.serialization.SerializationException

/**
 * Maps a gateway envelope to typed values. Unknown enum strings degrade to neutral/skipped rows
 * rather than failing the whole response: a newer gateway must not break an older app. Numbers
 * are never read from LLM text (and the wire format has no amount fields at all).
 */
internal object AiResponseParser {

    private const val MAX_DAY_OFFSET = 30
    private const val MAX_DRAFT_NOTES = 120

    fun parse(body: String): AiEnvelopeDto = try {
        val envelope = AiJson.decodeFromString<AiEnvelopeDto>(body)
        if (envelope.schemaVersion != AI_SCHEMA_VERSION) {
            throw AiException(AiFailureReason.INVALID_RESPONSE, "Unsupported AI schema ${envelope.schemaVersion}")
        }
        envelope
    } catch (exception: AiException) {
        throw exception
    } catch (exception: SerializationException) {
        throw AiException(AiFailureReason.INVALID_RESPONSE, "Malformed AI response", exception)
    } catch (exception: IllegalArgumentException) {
        throw AiException(AiFailureReason.INVALID_RESPONSE, "Malformed AI response", exception)
    }

    fun suggestions(body: String): List<AiCategorySuggestion> = parse(body).suggestions.orEmpty().mapNotNull { dto ->
        val id = dto.categoryId.trim()
        if (id.isEmpty() || dto.confidence !in 0.0..1.0) {
            null
        } else {
            AiCategorySuggestion(id, dto.confidence.toFloat())
        }
    }

    fun analysis(body: String): AiAnalysisPayload = parse(body).let { envelope ->
        AiAnalysisPayload(
            insights = envelope.insights.orEmpty().mapNotNull(::insight),
            narrative = envelope.narrative?.takeIf { it.isNotBlank() },
            generatedAt = envelope.generatedAt,
        )
    }

    fun budgetAdvice(body: String, budgetId: String): AiBudgetAdvice = parse(body).let { envelope ->
        val advice = envelope.advice ?: throw AiException(AiFailureReason.INVALID_RESPONSE, "Missing advice")
        AiBudgetAdvice(
            budgetId = budgetId,
            kind = advice.kind.toAdviceKind(),
            categoryId = advice.categoryId?.takeIf { it.isNotBlank() },
            limitBucket = advice.limitBucket,
            rationaleKey = advice.rationaleKey,
            narrative = advice.narrative?.takeIf { it.isNotBlank() },
            generatedAt = envelope.generatedAt,
        )
    }

    fun chat(body: String): AiChatReply = parse(body).let { envelope ->
        val reply = envelope.reply ?: throw AiException(AiFailureReason.INVALID_RESPONSE, "Missing reply")
        AiChatReply(
            text = reply.text,
            actions = reply.actions.orEmpty().map { AiChatSuggestedAction(it.type, it.targetId) },
            generatedAt = envelope.generatedAt,
        )
    }

    fun draft(body: String): AiTransactionDraft = parse(body).let { envelope ->
        val value = envelope.draft ?: throw AiException(AiFailureReason.INVALID_RESPONSE, "Missing draft")
        AiTransactionDraft(
            type = value.type?.takeIf { it.isNotBlank() },
            amount = value.amount,
            categoryName = value.categoryName?.takeIf { it.isNotBlank() },
            categoryKey = value.categoryKey?.takeIf { it.isNotBlank() },
            dayOffset = value.dayOffset?.coerceIn(-MAX_DAY_OFFSET, 0),
            notes = value.notes?.take(MAX_DRAFT_NOTES)?.takeIf { it.isNotBlank() },
        )
    }

    fun predictionNarrative(body: String): AiPredictionNarrative = parse(body).let { envelope ->
        AiPredictionNarrative(
            drivers = envelope.drivers.orEmpty().mapNotNull { dto ->
                val id = dto.categoryId.trim()
                if (id.isEmpty()) null else AiPredictionDriver(id, dto.direction.toDirection(), dto.narrative)
            },
            narrative = envelope.narrative?.takeIf { it.isNotBlank() },
            generatedAt = envelope.generatedAt,
        )
    }

    private fun insight(dto: AiInsightDto): AiInsight? {
        val kind = runCatching { AiInsightKind.valueOf(dto.kind.trim().uppercase()) }.getOrNull() ?: return null
        return AiInsight(
            kind = kind,
            categoryId = dto.categoryId?.takeIf { it.isNotBlank() },
            direction = dto.direction.toDirection(),
            magnitudeBucket = dto.magnitudeBucket,
            narrative = dto.narrative,
        )
    }

    private fun String?.toDirection(): AiDirection = when (this?.trim()?.uppercase()) {
        "UP", "INCREASE" -> AiDirection.UP
        "DOWN", "DECREASE" -> AiDirection.DOWN
        else -> AiDirection.NEUTRAL
    }

    private fun String.toAdviceKind(): AiAdviceKind = runCatching {
        AiAdviceKind.valueOf(trim().uppercase())
    }.getOrDefault(AiAdviceKind.REVIEW)
}
