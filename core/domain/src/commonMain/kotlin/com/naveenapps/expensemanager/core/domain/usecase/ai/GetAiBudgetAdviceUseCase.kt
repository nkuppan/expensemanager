package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.domain.usecase.budget.BudgetUiModel
import com.naveenapps.expensemanager.core.domain.usecase.budget.GetBudgetsUseCase
import com.naveenapps.expensemanager.core.model.BudgetStatus
import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiBudgetAdviceLine
import com.naveenapps.expensemanager.core.model.ai.AiBudgetInput
import com.naveenapps.expensemanager.core.model.ai.AiCategoryShare
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import kotlinx.coroutines.flow.first

/** Deterministic per-budget advice; the gateway may add prose but never a limit or percentage. */
class GetAiBudgetAdviceUseCase(
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val aiRepository: AiRepository,
    private val consentRepository: AiConsentRepository,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(locale: String = "en"): List<AiBudgetAdviceLine> {
        val budgets = getBudgetsUseCase().first()
        if (budgets.isEmpty()) return emptyList()

        val lines = budgets.map { it.toAdvice() }
        if (consentRepository.consentState().first().canTransmit) {
            val top = budgets.maxByOrNull { it.percent }
            if (top != null) {
                val result = aiRepository.budgetAdvice(
                    AiBudgetInput(
                        budgetId = top.id,
                        periodKey = top.selectedMonth,
                        utilizationBucket = bucket(top.percent),
                        daysLeftBucket = "unknown",
                        categoryShares = emptyList<AiCategoryShare>(),
                        locale = locale,
                    ),
                )
                if (result is Resource.Error) analyticsRepository.logFailure("ai_budget_advice", result.exception)
                // The returned advice is intentionally not used for numbers; local advice stands.
            }
        }
        return lines
    }

    private fun BudgetUiModel.toAdvice(): AiBudgetAdviceLine {
        val percent = percent.toInt()
        val advice = when (status) {
            BudgetStatus.SAFE -> "You're on track. Keep your current pace."
            BudgetStatus.WATCH -> "You're using this budget steadily. Watch the remaining half."
            BudgetStatus.RISK -> "Spending is high. Slow down for the rest of the period."
            BudgetStatus.OVER -> "This budget is already exceeded. Review the largest expenses."
        }
        return AiBudgetAdviceLine(
            title = title.text(),
            status = status,
            spent = transactionAmount.amountString.orEmpty(),
            limit = amount.amountString.orEmpty(),
            percent = percent,
            advice = advice,
        )
    }

    private fun BudgetTitle.text() = when (this) {
        is BudgetTitle.Custom -> name
        BudgetTitle.ThisMonth -> "This month"
        BudgetTitle.ThisYear -> "This year"
        is BudgetTitle.Month -> firstDay.toString()
        is BudgetTitle.Period -> label
    }

    private fun bucket(percent: Float) = when {
        percent <= 35f -> "low"
        percent <= 60f -> "medium"
        percent <= 85f -> "high"
        else -> "over"
    }
}
