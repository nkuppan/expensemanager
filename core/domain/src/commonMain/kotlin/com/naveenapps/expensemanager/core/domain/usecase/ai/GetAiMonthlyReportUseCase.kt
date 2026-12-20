package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetPeriodComparisonUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetSpendingInsightsUseCase
import com.naveenapps.expensemanager.core.model.ai.AiAnalysisInput
import com.naveenapps.expensemanager.core.model.ai.AiCategoryLine
import com.naveenapps.expensemanager.core.model.ai.AiCategoryShare
import com.naveenapps.expensemanager.core.model.ai.AiMonthlyReport
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import kotlin.math.abs
import kotlinx.coroutines.flow.first

/**
 * Builds the monthly analysis from the app's own data. The gateway, when consented and reachable,
 * only adds a plain-language narrative — it never supplies the amounts or percentages.
 */
class GetAiMonthlyReportUseCase(
    private val getSpendingInsightsUseCase: GetSpendingInsightsUseCase,
    private val getPeriodComparisonUseCase: GetPeriodComparisonUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val aiRepository: AiRepository,
    private val consentRepository: AiConsentRepository,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(locale: String = "en"): AiMonthlyReport {
        val insights = getSpendingInsightsUseCase().first()
        val comparison = getPeriodComparisonUseCase().first()
        val currency = getCurrencyUseCase().first()
        val money = { value: Double -> getFormattedAmountUseCase(value, currency).amountString.orEmpty() }

        val topCategories = insights.categories.take(TOP_CATEGORY_LIMIT).map { spend ->
            AiCategoryLine(
                name = spend.category.name,
                amount = money(spend.total),
                sharePercent = (spend.share * 100).toInt(),
            )
        }
        val savings = insights.savingsRate?.let { "${(it * 100).toInt()}%" } ?: "—"
        val comparisonText = comparison?.let {
            val change = if (it.previousExpense > 0) {
                ((it.currentExpense - it.previousExpense) / it.previousExpense) * 100
            } else {
                0.0
            }
            "${if (change >= 0) "+" else ""}${change.toInt()}% vs previous period"
        }

        var narrative: String? = null
        var offline = false
        if (consentRepository.consentState().first().canTransmit) {
            val shares = insights.categories.take(TOP_CATEGORY_LIMIT).map { spend ->
                AiCategoryShare(spend.category.id, bucket(spend.share))
            }
            val result = aiRepository.monthlyAnalysis(
                AiAnalysisInput(
                    periodKey = comparison?.type?.name ?: "ALL",
                    categoryShares = shares,
                    totalExpenseBucket = bucket((if (insights.totalExpense > 0) insights.totalExpense / shares.size.coerceAtLeast(1) else 0.0).toFloat()),
                    savingsRateBucket = bucket(insights.savingsRate ?: 0f),
                    locale = locale,
                ),
            )
            when (result) {
                is com.naveenapps.expensemanager.core.model.Resource.Success ->
                    narrative = result.data.narrative

                is com.naveenapps.expensemanager.core.model.Resource.Error -> {
                    analyticsRepository.logFailure("ai_analysis", result.exception)
                    offline = true
                }
            }
        } else {
            offline = true
        }

        return AiMonthlyReport(
            totalExpense = money(insights.totalExpense),
            totalIncome = money(insights.totalIncome),
            savingsRate = savings,
            topCategories = topCategories,
            biggestExpense = insights.biggestExpenses.firstOrNull()?.notes?.takeIf { it.isNotBlank() }
                ?.let { "$it — ${money(insights.biggestExpenses.first().amount.amount)}" },
            comparison = comparisonText,
            narrative = narrative,
            isOffline = offline,
        )
    }

    private fun bucket(value: Float): String = when {
        abs(value) < 0.15 -> "low"
        abs(value) < 0.5 -> "medium"
        else -> "high"
    }

    private companion object {
        const val TOP_CATEGORY_LIMIT = 4
    }
}
