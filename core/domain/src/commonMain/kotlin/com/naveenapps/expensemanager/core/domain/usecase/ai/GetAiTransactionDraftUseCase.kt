package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.ai.AiCategoryOption
import com.naveenapps.expensemanager.core.model.ai.AiDraftInput
import com.naveenapps.expensemanager.core.model.ai.AiTransactionDraft
import com.naveenapps.expensemanager.core.model.ai.ResolvedAiDraft
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus

data class AiDraftResult(
    val draft: ResolvedAiDraft? = null,
    val needsConsent: Boolean = false,
    val invalid: Boolean = false,
    val failureReason: AiFailureReason? = null,
    /** True when no request was made (or it failed) and the on-device parser produced the draft. */
    val usedLocalFallback: Boolean = false,
)

/**
 * Turns a sentence into a *validated* transaction draft. The gateway only extracts fields; this
 * use case owns all decisions: amount sanity, type, local category resolution and the date. No
 * text or amount is transmitted unless the user has opted in.
 */
class GetAiTransactionDraftUseCase(
    private val aiRepository: AiRepository,
    private val consentRepository: AiConsentRepository,
    private val getAllCategoryUseCase: GetAllCategoryUseCase,
    private val analyticsRepository: AnalyticsRepository,
    private val localParser: TransactionDraftParser = TransactionDraftParser,
) {
    suspend operator fun invoke(
        text: String,
        currencyCode: String,
        locale: String = "en",
    ): AiDraftResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return AiDraftResult(invalid = true)
        if (!consentRepository.consentState().first().canTransmit) {
            return AiDraftResult(needsConsent = true)
        }

        val categories = getAllCategoryUseCase().first()
        val result = aiRepository.parseTransaction(
            AiDraftInput(
                text = trimmed,
                categories = categories.map { AiCategoryOption(it.id, it.name) },
                currencyCode = currencyCode,
                locale = locale,
            ),
        )

        val fromGateway = when (result) {
            is Resource.Success -> resolve(result.data, categories, trimmed)

            is Resource.Error -> {
                analyticsRepository.logFailure("ai_draft", result.exception)
                null
            }
        }
        if (fromGateway != null && !fromGateway.invalid && fromGateway.draft != null) return fromGateway

        // Gateway missing or unusable: fall back to the on-device parser. Nothing is transmitted,
        // so the user still gets a transaction draft instead of a dead end.
        val local = localParser.parse(trimmed, categories)
        if (local != null) {
            return AiDraftResult(
                draft = ResolvedAiDraft(
                    type = local.type,
                    amount = local.amount,
                    category = local.category,
                    date = resolveDate(local.dayOffset),
                    notes = local.notes,
                ),
                usedLocalFallback = true,
            )
        }

        return if (result is Resource.Error) {
            AiDraftResult(
                failureReason = (result.exception as? AiException)?.reason ?: AiFailureReason.UNKNOWN,
            )
        } else {
            AiDraftResult(invalid = true)
        }
    }

    private fun resolve(
        draft: AiTransactionDraft,
        categories: List<Category>,
        originalText: String,
    ): AiDraftResult {
        val amount = draft.amount
        if (amount == null || !amount.isFinite() || amount <= 0.0) return AiDraftResult(invalid = true)

        val type = when (draft.type?.trim()?.uppercase()) {
            "EXPENSE" -> TransactionType.EXPENSE
            "INCOME" -> TransactionType.INCOME
            else -> return AiDraftResult(invalid = true)
        }
        val category = resolveCategory(draft, categories, type)
        val date = resolveDate(draft.dayOffset)
        val notes = draft.notes?.take(MAX_NOTES)?.trim()?.ifEmpty { null }
            ?: originalText.take(MAX_NOTES)

        return AiDraftResult(
            draft = ResolvedAiDraft(type, amount, category, date, notes),
        )
    }

    private fun resolveCategory(
        draft: AiTransactionDraft,
        categories: List<Category>,
        type: TransactionType,
    ): Category? {
        val categoryType = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        val candidates = categories.filter { it.type == categoryType }
        val byKey = draft.categoryKey?.let { key -> candidates.firstOrNull { it.defaultKey == key } }
        val byName = draft.categoryName?.let { name ->
            candidates.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: candidates.firstOrNull { it.name.contains(name, ignoreCase = true) }
        }
        return byKey ?: byName
    }

    private fun resolveDate(dayOffset: Int?): Instant {
        val now = Clock.System.now()
        val days = (dayOffset ?: 0).coerceIn(-MAX_PAST_DAYS, 0)
        return if (days == 0) now else now.minus(-days, DateTimeUnit.DAY, TimeZone.currentSystemDefault())
    }

    private companion object {
        const val MAX_NOTES = 120
        const val MAX_PAST_DAYS = 30
    }
}
