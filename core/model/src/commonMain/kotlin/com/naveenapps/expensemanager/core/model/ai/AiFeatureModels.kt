package com.naveenapps.expensemanager.core.model.ai

import com.naveenapps.expensemanager.core.model.BudgetStatus

/** Every money string here is produced by app code; the gateway only supplies optional prose. */
data class AiCategoryLine(
    val name: String,
    val amount: String,
    val sharePercent: Int,
)

data class AiMonthlyReport(
    val totalExpense: String,
    val totalIncome: String,
    val savingsRate: String,
    val topCategories: List<AiCategoryLine>,
    val biggestExpense: String?,
    val comparison: String?,
    val narrative: String?,
    val isOffline: Boolean,
)

data class AiBudgetAdviceLine(
    val title: String,
    val status: BudgetStatus,
    val spent: String,
    val limit: String,
    val percent: Int,
    val advice: String,
)

data class AiChatAnswer(
    val text: String,
    val suggestions: List<String>,
    val isOffline: Boolean,
)

data class AiChatEntry(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isOffline: Boolean = false,
)
