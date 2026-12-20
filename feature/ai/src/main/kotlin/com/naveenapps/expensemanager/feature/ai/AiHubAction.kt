package com.naveenapps.expensemanager.feature.ai

sealed class AiHubAction {
    data class SelectTab(val tab: Int) : AiHubAction()
    data object Refresh : AiHubAction()
    data class SetQuestion(val text: String) : AiHubAction()
    data object Send : AiHubAction()
    data class TipSelected(val text: String) : AiHubAction()
}
