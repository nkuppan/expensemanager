package com.naveenapps.expensemanager.feature.ai

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.ai.AiBudgetAdviceLine
import com.naveenapps.expensemanager.core.model.ai.AiChatEntry
import com.naveenapps.expensemanager.core.model.ai.AiMonthlyReport

@Stable
data class AiHubState(
    val tab: Int = 0,
    val report: AiMonthlyReport? = null,
    val advice: List<AiBudgetAdviceLine> = emptyList(),
    val messages: List<AiChatEntry> = emptyList(),
    val question: String = "",
    val isLoading: Boolean = false,
)
