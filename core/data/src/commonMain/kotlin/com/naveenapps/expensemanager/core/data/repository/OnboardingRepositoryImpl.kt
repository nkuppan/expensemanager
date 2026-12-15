package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.OnboardingDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.model.SetupChecklist
import com.naveenapps.expensemanager.core.model.SetupTask
import com.naveenapps.expensemanager.core.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class OnboardingRepositoryImpl(
    private val dataStore: OnboardingDataStore,
    private val dispatchers: AppCoroutineDispatchers,
) : OnboardingRepository {

    override fun getCurrentStep(): Flow<OnboardingStep?> = dataStore.getCurrentStep()

    override suspend fun setCurrentStep(step: OnboardingStep) {
        withContext(dispatchers.io) { dataStore.setCurrentStep(step) }
    }

    override fun getGoals(): Flow<Set<OnboardingGoal>> = dataStore.getGoals()

    override suspend fun setGoals(goals: Set<OnboardingGoal>) {
        withContext(dispatchers.io) { dataStore.setGoals(goals) }
    }

    override fun getChecklist(): Flow<SetupChecklist?> = dataStore.getChecklist()

    override suspend fun startChecklist(tasks: List<SetupTask>, startedAt: Long) {
        withContext(dispatchers.io) { dataStore.startChecklist(tasks, startedAt) }
    }

    override suspend fun dismissChecklist() {
        withContext(dispatchers.io) { dataStore.setChecklistDismissed() }
    }

    override suspend fun addDoneTask(task: SetupTask) {
        withContext(dispatchers.io) { dataStore.addDoneTask(task) }
    }

    override suspend fun completeChecklist() {
        withContext(dispatchers.io) { dataStore.setChecklistCompleted() }
    }
}
