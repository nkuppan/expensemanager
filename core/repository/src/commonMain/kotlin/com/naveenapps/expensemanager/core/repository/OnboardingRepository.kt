package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.model.SetupChecklist
import com.naveenapps.expensemanager.core.model.SetupTask
import kotlinx.coroutines.flow.Flow

/** The guided onboarding's progress and Home's setup checklist. */
interface OnboardingRepository {

    /** Where an unfinished onboarding stopped; null before it starts and after it ends. */
    fun getCurrentStep(): Flow<OnboardingStep?>

    suspend fun setCurrentStep(step: OnboardingStep)

    fun getGoals(): Flow<Set<OnboardingGoal>>

    suspend fun setGoals(goals: Set<OnboardingGoal>)

    /** Null for anyone who didn't finish the guided flow: they keep the old Home card. */
    fun getChecklist(): Flow<SetupChecklist?>

    suspend fun startChecklist(tasks: List<SetupTask>, startedAt: Long)

    suspend fun dismissChecklist()

    suspend fun addDoneTask(task: SetupTask)

    suspend fun completeChecklist()
}
