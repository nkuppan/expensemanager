package com.naveenapps.expensemanager.feature.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.ai.SetAiGuideCompletedUseCase
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AiGuideViewModel(
    private val setCompletedUseCase: SetAiGuideCompletedUseCase,
    private val navigator: AppComposeNavigator,
) : ViewModel() {

    private val _state = MutableStateFlow(AiGuideState())
    val state = _state.asStateFlow()

    fun processAction(action: AiGuideAction) {
        when (action) {
            AiGuideAction.Next -> _state.update {
                it.copy(step = (it.step + 1).coerceAtMost(TOTAL_STEPS - 1))
            }

            AiGuideAction.Previous -> _state.update {
                it.copy(step = (it.step - 1).coerceAtLeast(0))
            }

            AiGuideAction.Finish -> finish()
        }
    }

    private fun finish() {
        viewModelScope.launch {
            setCompletedUseCase()
            navigator.popBackStack()
        }
    }

    private companion object {
        const val TOTAL_STEPS = 6
    }
}
