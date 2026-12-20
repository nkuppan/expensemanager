package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.database.dao.AiCacheDao
import com.naveenapps.expensemanager.core.database.entity.AiCacheEntity
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisInput
import com.naveenapps.expensemanager.core.model.ai.AiCategorizationInput
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisPayload
import com.naveenapps.expensemanager.core.model.ai.AiCategorySuggestion
import com.naveenapps.expensemanager.core.model.ai.AiBudgetAdvice
import com.naveenapps.expensemanager.core.model.ai.AiBudgetInput
import com.naveenapps.expensemanager.core.model.ai.AiChatInput
import com.naveenapps.expensemanager.core.model.ai.AiChatReply
import com.naveenapps.expensemanager.core.model.ai.AiDraftInput
import com.naveenapps.expensemanager.core.model.ai.AiPredictionInput
import com.naveenapps.expensemanager.core.model.ai.AiPredictionNarrative
import com.naveenapps.expensemanager.core.model.ai.AiTransactionDraft
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Android client of the SpendWise AI gateway. Consent is checked here as well as in the use-case
 * layer; a failure never leaves the app and is mapped to [AiException] so callers can fall back.
 */
class AiRepositoryImpl(
    private val transport: AiTransport,
    private val sessionProvider: AiSessionProvider,
    private val consentRepository: AiConsentRepository,
    private val cacheDao: AiCacheDao,
    private val dispatchers: AppCoroutineDispatchers,
    private val analyticsRepository: AnalyticsRepository,
) : AiRepository {

    override suspend fun suggestCategory(input: AiCategorizationInput): Resource<List<AiCategorySuggestion>> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("categorize", body, "/v1/ai/categorize", CATEGORY_TTL) { raw ->
            AiResponseParser.suggestions(raw)
        }
    }

    override suspend fun monthlyAnalysis(input: AiAnalysisInput): Resource<AiAnalysisPayload> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("analysis", body, "/v1/ai/analysis/monthly", ANALYSIS_TTL) { raw ->
            AiResponseParser.analysis(raw)
        }
    }

    override suspend fun budgetAdvice(input: AiBudgetInput): Resource<AiBudgetAdvice> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("budget_advice", body, "/v1/ai/budget/advice", ANALYSIS_TTL) { raw ->
            AiResponseParser.budgetAdvice(raw, input.budgetId)
        }
    }

    override suspend fun chat(input: AiChatInput): Resource<AiChatReply> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("chat", body, "/v1/ai/chat", CHAT_TTL) { raw -> AiResponseParser.chat(raw) }
    }

    override suspend fun predictionNarrative(input: AiPredictionInput): Resource<AiPredictionNarrative> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("prediction", body, "/v1/ai/predict", ANALYSIS_TTL) { raw ->
            AiResponseParser.predictionNarrative(raw)
        }
    }

    override suspend fun parseTransaction(input: AiDraftInput): Resource<AiTransactionDraft> {
        val body = AiJson.encodeToString(input.toRequest())
        return request("draft", body, "/v1/ai/parse-transaction", DRAFT_TTL) { raw ->
            AiResponseParser.draft(raw)
        }
    }

    override suspend fun clearCache() = withContext(dispatchers.io) {
        cacheDao.clearAll()
        sessionProvider.clear()
    }

    /**
     * Consent → fresh cache → gateway → cache. The cached value is the gateway's raw JSON, so a
     * cache hit is parsed by exactly the same code as a live response (no duplicate mapping).
     */
    private suspend fun <T> request(
        feature: String,
        requestBody: String,
        path: String,
        ttlMillis: Long,
        parse: (String) -> T,
    ): Resource<T> = withContext(dispatchers.io) {
        val consent = consentRepository.consentState().first()
        if (!consent.canTransmit) {
            return@withContext Resource.Error(AiException(AiFailureReason.CONSENT_REQUIRED))
        }
        if (!isAiGatewayConfigured) {
            return@withContext Resource.Error(AiException(AiFailureReason.DISABLED, "Gateway not configured"))
        }

        val key = "$feature:${requestBody.hashCode()}"
        val now = Clock.System.now()
        val cached = cacheDao.find(key)
        if (cached != null && cached.expiresOn > now) {
            val parsed = runCatching { parse(cached.payload) }.getOrNull()
            if (parsed != null) return@withContext Resource.Success(parsed)
        }

        try {
            val token = sessionProvider.token()
            val raw = transport.post(
                path = path,
                body = requestBody,
                headers = mapOf("Authorization" to "Bearer $token"),
            )
            val expiresAt = Instant.fromEpochMilliseconds(now.toEpochMilliseconds() + ttlMillis)
            cacheDao.upsert(
                AiCacheEntity(
                    key = key,
                    payload = raw,
                    locale = null,
                    createdOn = now,
                    expiresOn = expiresAt,
                    schemaVersion = AI_SCHEMA_VERSION,
                ),
            )
            Resource.Success(parse(raw))
        } catch (exception: AiException) {
            analyticsRepository.logFailure("ai_$feature", exception)
            Resource.Error(exception)
        } catch (exception: Exception) {
            val failure = AiException(AiFailureReason.OFFLINE, "AI request failed", exception)
            analyticsRepository.logFailure("ai_$feature", failure)
            Resource.Error(failure)
        }
    }

    private companion object {
        const val CATEGORY_TTL = 24L * 60 * 60 * 1_000
        const val ANALYSIS_TTL = 7L * 24 * 60 * 60 * 1_000
        const val CHAT_TTL = 60L * 60 * 1_000
        const val DRAFT_TTL = 5L * 60 * 1_000
    }
}
