package com.naveenapps.expensemanager.feature.ai

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiBudgetAdviceUseCase
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiChatReplyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.ai.GetAiMonthlyReportUseCase
import com.naveenapps.expensemanager.core.model.ai.AiCategoryLine
import com.naveenapps.expensemanager.core.model.ai.AiChatAnswer
import com.naveenapps.expensemanager.core.model.ai.AiMonthlyReport
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AiHubViewModelTest : BaseCoroutineTest() {

    private val reportUseCase: GetAiMonthlyReportUseCase = mock()
    private val adviceUseCase: GetAiBudgetAdviceUseCase = mock()
    private val chatUseCase: GetAiChatReplyUseCase = mock()

    private val report = AiMonthlyReport(
        totalExpense = "₹5,000",
        totalIncome = "₹20,000",
        savingsRate = "75%",
        topCategories = listOf(AiCategoryLine("Food", "₹3,000", 60)),
        biggestExpense = "Lunch — ₹500",
        comparison = "+10% vs previous period",
        narrative = null,
        isOffline = true,
    )

    private fun viewModel(): AiHubViewModel {
        runBlocking {
            whenever(reportUseCase.invoke(any())).thenReturn(report)
            whenever(adviceUseCase.invoke(any())).thenReturn(emptyList())
            whenever(chatUseCase.invoke(any(), any())).thenReturn(AiChatAnswer("You spent ₹5,000.", emptyList(), true))
        }
        return AiHubViewModel(SavedStateHandle(), reportUseCase, adviceUseCase, chatUseCase)
    }

    @Test
    fun `loads monthly analysis on open`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        assertThat(vm.state.value.report).isEqualTo(report)
    }

    @Test
    fun `sending a question appends user and assistant messages`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.processAction(AiHubAction.SetQuestion("Show my spending summary"))
        vm.processAction(AiHubAction.Send)
        advanceUntilIdle()

        assertThat(vm.state.value.messages).hasSize(2)
        assertThat(vm.state.value.messages.first().isUser).isTrue()
        assertThat(vm.state.value.messages.last().text).contains("₹5,000")
    }
}
