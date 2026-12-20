package com.naveenapps.expensemanager.feature.ai

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiBudgetAdviceUseCase
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiChatReplyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiMonthlyReportUseCase
import com.naveenapps.expensemanager.core.model.ai.AiChatEntry
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AiHubViewModel(
    savedStateHandle: SavedStateHandle,
    private val reportUseCase: GetAiMonthlyReportUseCase,
    private val adviceUseCase: GetAiBudgetAdviceUseCase,
    private val chatReplyUseCase: GetAiChatReplyUseCase,
) : ViewModel() {

    private val locale = savedStateHandle.get<String>("locale")?.ifBlank { "en" } ?: "en"

    private val _state = MutableStateFlow(AiHubState())
    val state = _state.asStateFlow()

    init {
        refresh()
    }

    fun processAction(action: AiHubAction) {
        when (action) {
            is AiHubAction.SelectTab -> _state.update { it.copy(tab = action.tab) }
            AiHubAction.Refresh -> refresh()
            is AiHubAction.SetQuestion -> _state.update { it.copy(question = action.text) }
            AiHubAction.Send -> send(_state.value.question)
            is AiHubAction.TipSelected -> send(action.text)
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val report = reportUseCase(locale)
            val advice = adviceUseCase(locale)
            _state.update { it.copy(report = report, advice = advice, isLoading = false) }
        }
    }

    private fun send(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _state.value.isLoading) return
        _state.update {
            it.copy(
                tab = TAB_CHAT,
                question = "",
                isLoading = true,
                messages = it.messages + AiChatEntry(Uuid.random().toString(), true, trimmed),
            )
        }
        viewModelScope.launch {
            val answer = chatReplyUseCase(trimmed, locale)
            _state.update {
                it.copy(
                    isLoading = false,
                    messages = it.messages + AiChatEntry(
                        id = Uuid.random().toString(),
                        isUser = false,
                        text = answer.text,
                        isOffline = answer.isOffline,
                    ),
                )
            }
        }
    }

    private companion object {
        const val TAB_CHAT = 2
    }
}
