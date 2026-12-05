package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.naveenapps.expensemanager.core.model.ONBOARDING_VERSION
import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.model.SetupChecklist
import com.naveenapps.expensemanager.core.model.SetupTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Progress through the guided onboarding, the chosen goals and Home's setup checklist. */
class OnboardingDataStore(private val dataStore: DataStore<Preferences>) {

    fun getCurrentStep(): Flow<OnboardingStep?> = dataStore.data.map { OnboardingStep.fromKey(it[KEY_STEP]) }

    suspend fun setCurrentStep(step: OnboardingStep) = dataStore.edit { it[KEY_STEP] = step.key }

    fun getGoals(): Flow<Set<OnboardingGoal>> = dataStore.data.map { preferences ->
        preferences[KEY_GOALS].orEmpty().mapNotNull { OnboardingGoal.fromKey(it) }.toSet()
    }

    suspend fun setGoals(goals: Set<OnboardingGoal>) = dataStore.edit { preferences ->
        preferences[KEY_GOALS] = goals.map { it.key }.toSet()
    }

    /** Null for anyone who didn't finish the guided flow (everyone from before it). */
    fun getChecklist(): Flow<SetupChecklist?> = dataStore.data.map { preferences ->
        val startedAt = preferences[KEY_CHECKLIST_STARTED_AT] ?: return@map null
        SetupChecklist(
            tasks = preferences[KEY_CHECKLIST_TASKS].orEmpty().split(",").mapNotNull { SetupTask.fromKey(it) },
            startedAt = startedAt,
            isDismissed = preferences[KEY_CHECKLIST_DISMISSED] ?: false,
            doneTasks = preferences[KEY_CHECKLIST_DONE].orEmpty().mapNotNull { SetupTask.fromKey(it) }.toSet(),
            isCompleted = preferences[KEY_CHECKLIST_COMPLETED] ?: false,
        )
    }

    suspend fun startChecklist(tasks: List<SetupTask>, startedAt: Long) = dataStore.edit { preferences ->
        preferences[KEY_VERSION] = ONBOARDING_VERSION
        preferences[KEY_CHECKLIST_TASKS] = tasks.joinToString(",") { it.key }
        preferences[KEY_CHECKLIST_STARTED_AT] = startedAt
        preferences.remove(KEY_STEP)
    }

    suspend fun setChecklistDismissed() = dataStore.edit { it[KEY_CHECKLIST_DISMISSED] = true }

    suspend fun addDoneTask(task: SetupTask) = dataStore.edit { preferences ->
        preferences[KEY_CHECKLIST_DONE] = preferences[KEY_CHECKLIST_DONE].orEmpty() + task.key
    }

    suspend fun setChecklistCompleted() = dataStore.edit { it[KEY_CHECKLIST_COMPLETED] = true }

    companion object {
        private val KEY_VERSION = intPreferencesKey("onboarding_version")
        private val KEY_STEP = stringPreferencesKey("onboarding_step")
        private val KEY_GOALS = stringSetPreferencesKey("onboarding_goals")
        private val KEY_CHECKLIST_TASKS = stringPreferencesKey("setup_checklist_tasks")
        private val KEY_CHECKLIST_STARTED_AT = longPreferencesKey("setup_checklist_started_at")
        private val KEY_CHECKLIST_DISMISSED = booleanPreferencesKey("setup_checklist_dismissed")
        private val KEY_CHECKLIST_DONE = stringSetPreferencesKey("setup_checklist_done")
        private val KEY_CHECKLIST_COMPLETED = booleanPreferencesKey("setup_checklist_completed")
    }
}
