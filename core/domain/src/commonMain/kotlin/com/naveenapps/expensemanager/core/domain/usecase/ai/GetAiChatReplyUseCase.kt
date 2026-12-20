package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.domain.usecase.budget.GetBudgetsUseCase
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiChatAnswer
import com.naveenapps.expensemanager.core.model.ai.AiChatInput
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first

/**
 * Answers questions about the user's expenses. All figures come from
 * [GetAiMonthlyReportUseCase]; a gateway reply is used only as optional prose and never as the
 * source of a number. No money or free text is sent unless the user has opted in.
 */
class GetAiChatReplyUseCase(
    private val reportUseCase: GetAiMonthlyReportUseCase,
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val aiRepository: AiRepository,
    private val consentRepository: AiConsentRepository,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(question: String, locale: String = "en"): AiChatAnswer {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return AiChatAnswer("Ask me about your spending.", emptyList(), true)

        val report = reportUseCase(locale)
        val budgets = getBudgetsUseCase().first()
        val local = localAnswer(trimmed, report, budgets.size)

        var offline = true
        if (consentRepository.consentState().first().canTransmit) {
            val result = aiRepository.chat(
                AiChatInput(
                    message = trimmed.take(MAX_MESSAGE),
                    conversationId = Uuid.random().toString(),
                    contextSummary = "categories:${report.topCategories.size};budgets:$budgets.size",
                    locale = locale,
                ),
            )
            when (result) {
                is Resource.Success -> {
                    offline = false
                    // Prose only; the deterministic local figures above remain authoritative.
                }

                is Resource.Error -> analyticsRepository.logFailure("ai_chat", result.exception)
            }
        }

        return AiChatAnswer(local, SUGGESTIONS, offline)
    }

    private fun localAnswer(question: String, report: com.naveenapps.expensemanager.core.model.ai.AiMonthlyReport, budgetCount: Int): String {
        val q = question.lowercase()
        return when {
            BUDGET_WORDS.any { q.contains(it) } ->
                if (budgetCount == 0) {
                    "You haven't set a budget yet."
                } else {
                    "You have $budgetCount budget(s). Open Budget advisor for each one's status and pace."
                }

            CATEGORY_WORDS.any { q.contains(it) } ->
                report.topCategories.firstOrNull()?.let { "Your biggest category is ${it.name}: ${it.amount} (${it.sharePercent}%)." }
                    ?: "No category spending in this period yet."

            SAVING_WORDS.any { q.contains(it) } ->
                "Your savings rate is ${report.savingsRate}. A good next step is to review ${report.topCategories.firstOrNull()?.name ?: "your largest category"}."

            TREND_WORDS.any { q.contains(it) } ->
                report.comparison ?: "There's no previous period to compare with yet."

            else -> "This period you spent ${report.totalExpense} and received ${report.totalIncome}. Ask me about categories, savings or budgets."
        }
    }

    private companion object {
        const val MAX_MESSAGE = 500
        val BUDGET_WORDS = listOf("budget", "limit", "plan")
        val CATEGORY_WORDS = listOf("categor", "most", "biggest", "where")
        val SAVING_WORDS = listOf("sav", "tip", "reduce", "cut")
        val TREND_WORDS = listOf("trend", "month", "compare", "last period")
        val SUGGESTIONS = listOf(
            "Show my spending summary",
            "Which category costs the most?",
            "Give me saving tips",
            "Monthly expense trend",
        )
    }
}
