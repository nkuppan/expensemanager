package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisInput
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisPayload
import com.naveenapps.expensemanager.core.model.ai.AiBudgetAdvice
import com.naveenapps.expensemanager.core.model.ai.AiBudgetInput
import com.naveenapps.expensemanager.core.model.ai.AiCategorySuggestion
import com.naveenapps.expensemanager.core.model.ai.AiChatInput
import com.naveenapps.expensemanager.core.model.ai.AiChatReply
import com.naveenapps.expensemanager.core.model.ai.AiCategorizationInput
import com.naveenapps.expensemanager.core.model.ai.AiDraftInput
import com.naveenapps.expensemanager.core.model.ai.AiPredictionInput
import com.naveenapps.expensemanager.core.model.ai.AiPredictionNarrative
import com.naveenapps.expensemanager.core.model.ai.AiTransactionDraft

/**
 * Client of the first-party SpendWise AI gateway. Implementations must NEVER call an LLM
 * provider directly or hold a provider key; credentials stay on the backend. Every method must
 * short-circuit with [AiFailureReason.CONSENT_REQUIRED] before any transmission when the user has
 * not opted in, and map transport failures to [AiException] so callers can fall back offline.
 */
interface AiRepository {
    suspend fun suggestCategory(input: AiCategorizationInput): Resource<List<AiCategorySuggestion>>
    suspend fun monthlyAnalysis(input: AiAnalysisInput): Resource<AiAnalysisPayload>
    suspend fun budgetAdvice(input: AiBudgetInput): Resource<AiBudgetAdvice>
    suspend fun chat(input: AiChatInput): Resource<AiChatReply>
    suspend fun predictionNarrative(input: AiPredictionInput): Resource<AiPredictionNarrative>
    suspend fun parseTransaction(input: AiDraftInput): Resource<AiTransactionDraft>
    suspend fun clearCache()
}
