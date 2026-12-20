package com.naveenapps.expensemanager.core.data.repository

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
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import com.naveenapps.expensemanager.core.repository.AiRepository

/** iOS has no gateway client yet: the shared transaction form still resolves with a no-op. */
internal class IosAiRepository : AiRepository {
    private fun disabled(): Resource<Nothing> = Resource.Error(AiException(AiFailureReason.DISABLED))

    override suspend fun suggestCategory(input: AiCategorizationInput) = disabled()
    override suspend fun monthlyAnalysis(input: AiAnalysisInput) = disabled()
    override suspend fun budgetAdvice(input: AiBudgetInput) = disabled()
    override suspend fun chat(input: AiChatInput) = disabled()
    override suspend fun predictionNarrative(input: AiPredictionInput) = disabled()
    override suspend fun parseTransaction(input: AiDraftInput) = disabled()
    override suspend fun clearCache() = Unit
}
