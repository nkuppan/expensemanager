package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetPayeeSuggestionsUseCase
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.ai.AiCategorizationInput
import com.naveenapps.expensemanager.core.model.ai.AiCategoryOption
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import kotlinx.coroutines.flow.first

enum class SuggestionSource { LOCAL, AI, MIXED }

data class CategorySuggestionResult(
    val categories: List<Category> = emptyList(),
    val source: SuggestionSource = SuggestionSource.LOCAL,
    /** True when a local suggestion was shown but no data could be sent without opt-in. */
    val needsConsent: Boolean = false,
    val failureReason: AiFailureReason? = null,
)

/**
 * Blends the app's existing "same payee → same category" heuristic with a gateway suggestion.
 * The local result always wins if the AI is off, offline, or returns an unknown category id, so
 * the form behaves exactly as before for users who have not opted in.
 */
class SuggestCategoryUseCase(
    private val aiRepository: AiRepository,
    private val consentRepository: AiConsentRepository,
    private val getAllCategoryUseCase: GetAllCategoryUseCase,
    private val getPayeeSuggestionsUseCase: GetPayeeSuggestionsUseCase,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(
        type: TransactionType,
        note: String?,
        locale: String = "en",
    ): CategorySuggestionResult {
        val localIds = getPayeeSuggestionsUseCase(type, note).categoryIds
        if (type == TransactionType.TRANSFER || note.isNullOrBlank()) {
            return CategorySuggestionResult(source = SuggestionSource.LOCAL)
        }

        val allCategories = getAllCategoryUseCase().first()
        if (!consentRepository.consentState().first().canTransmit) {
            return CategorySuggestionResult(
                categories = localIds.mapNotNull { id -> allCategories.firstOrNull { it.id == id } }
                    .take(MAX_SUGGESTIONS),
                needsConsent = true,
            )
        }

        val matchingType = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        val options = allCategories.filter { it.type == matchingType }
            .map { AiCategoryOption(it.id, it.name) }
        if (options.isEmpty()) return CategorySuggestionResult(source = SuggestionSource.LOCAL)

        val result = aiRepository.suggestCategory(
            AiCategorizationInput(type = type.name, note = note, categories = options, locale = locale),
        )

        val byId = allCategories.associateBy { it.id }
        return when (result) {
            is Resource.Success -> {
                val aiCategories = result.data.mapNotNull { byId[it.categoryId] }
                    .filter { it.type == matchingType }
                val localCategories = localIds.mapNotNull { byId[it] }
                val merged = (aiCategories + localCategories).distinctBy { it.id }.take(MAX_SUGGESTIONS)
                CategorySuggestionResult(
                    categories = merged,
                    source = if (merged.size == aiCategories.size && aiCategories.isNotEmpty()) {
                        SuggestionSource.AI
                    } else {
                        SuggestionSource.MIXED
                    },
                )
            }

            is Resource.Error -> {
                analyticsRepository.logFailure("ai_categorize", result.exception)
                CategorySuggestionResult(
                    categories = localIds.mapNotNull { byId[it] }.take(MAX_SUGGESTIONS),
                    source = SuggestionSource.LOCAL,
                    failureReason = (result.exception as? com.naveenapps.expensemanager.core.repository.AiException)?.reason,
                )
            }
        }
    }

    private companion object {
        const val MAX_SUGGESTIONS = 3
    }
}
