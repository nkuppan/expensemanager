package com.naveenapps.expensemanager.feature.ai

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.ai.SetAiGuideCompletedUseCase
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class AiGuideViewModelTest : BaseCoroutineTest() {

    private val setCompleted: SetAiGuideCompletedUseCase = mock()
    private val navigator: AppComposeNavigator = mock()

    @Test
    fun `next advances one card and stops at the end`() = runTest {
        val vm = AiGuideViewModel(setCompleted, navigator)

        repeat(10) { vm.processAction(AiGuideAction.Next) }

        assertThat(vm.state.value.step).isEqualTo(5)
    }

    @Test
    fun `finish marks the tour completed and closes it`() = runTest {
        val vm = AiGuideViewModel(setCompleted, navigator)

        vm.processAction(AiGuideAction.Finish)
        advanceUntilIdle()

        runBlocking { verify(setCompleted).invoke() }
        verify(navigator).popBackStack()
    }
}
