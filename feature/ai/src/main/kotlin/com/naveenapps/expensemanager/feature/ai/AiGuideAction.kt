package com.naveenapps.expensemanager.feature.ai

sealed class AiGuideAction {
    data object Next : AiGuideAction()
    data object Previous : AiGuideAction()
    data object Finish : AiGuideAction()
}
