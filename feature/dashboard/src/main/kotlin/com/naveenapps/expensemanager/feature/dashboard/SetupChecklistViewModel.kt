package com.naveenapps.expensemanager.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.OnboardingRules
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.UpdateReminderStatusUseCase
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.SetupChecklist
import com.naveenapps.expensemanager.core.model.SetupTask
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.notification.NotificationScheduler
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsUserProperties
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.BudgetRepository
import com.naveenapps.expensemanager.core.repository.DebtRepository
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.OnboardingRepository
import com.naveenapps.expensemanager.core.repository.RecurringTransactionRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Home's setup checklist for people who came through the guided onboarding. A step ticks itself
 * off when the thing exists, whether it was done from the checklist or anywhere else.
 */
class SetupChecklistViewModel(
    private val onboardingRepository: OnboardingRepository,
    private val feedbackRepository: FeedbackRepository,
    budgetRepository: BudgetRepository,
    recurringTransactionRepository: RecurringTransactionRepository,
    debtRepository: DebtRepository,
    autoBackupRepository: AutoBackupRepository,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val updateReminderStatusUseCase: UpdateReminderStatusUseCase,
    private val notificationScheduler: NotificationScheduler,
    private val composeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SetupChecklistState())
    val state = _state.asStateFlow()

    private val phone = MutableStateFlow(SetupChecklistAction.PhoneState(notificationsAllowed = false, hasWidget = false))
    private var checklist: SetupChecklist? = null
    private val tapped = mutableSetOf<SetupTask>()
    private val recorded = mutableSetOf<SetupTask>()
    private var shownLogged = false
    private var completedLogged = false

    /** The reminder step was tapped and is waiting for notifications to be allowed. */
    private var reminderWanted = false

    init {
        val inData = combine(
            feedbackRepository.getTransactionCreatedCount(),
            budgetRepository.getBudgets(),
            recurringTransactionRepository.getAll(),
            debtRepository.getEntries(),
            autoBackupRepository.getSettings(),
        ) { transactions, budgets, recurring, debts, backup ->
            buildSet {
                if (transactions > 0) add(SetupTask.FIRST_TRANSACTION)
                if (budgets.isNotEmpty()) add(SetupTask.BUDGET)
                if (recurring.isNotEmpty()) add(SetupTask.BILL)
                if (debts.isNotEmpty()) add(SetupTask.DEBT)
                if (backup.isEnabled) add(SetupTask.BACKUP)
            }
        }
        combine(
            onboardingRepository.getChecklist(),
            inData,
            reminderTimeRepository.isReminderOn(),
            phone,
        ) { stored, data, reminderOn, phoneState ->
            val live = buildSet {
                addAll(data)
                if (reminderOn && phoneState.notificationsAllowed) add(SetupTask.REMINDER)
                if (phoneState.hasWidget) add(SetupTask.WIDGET)
            }
            stored to live
        }.onEach { (stored, live) -> update(stored, live) }
            .launchIn(viewModelScope)
    }

    private fun update(stored: SetupChecklist?, live: Set<SetupTask>) {
        checklist = stored
        if (stored == null) {
            _state.update { SetupChecklistState(mode = SetupChecklistMode.LEGACY) }
            return
        }
        val now = Clock.System.now().toEpochMilliseconds()
        if (!OnboardingRules.isChecklistVisible(stored, now)) {
            _state.update { SetupChecklistState(mode = SetupChecklistMode.HIDDEN) }
            return
        }
        // Once done, a step stays done even if the budget or rule is deleted later.
        val done = stored.tasks.filter { it in stored.doneTasks || it in live }
        val remaining = stored.tasks - done.toSet()
        if (!shownLogged) {
            shownLogged = true
            analyticsRepository.logEvent(
                AnalyticsEvents.SETUP_CHECKLIST_SHOWN,
                mapOf(AnalyticsParams.COUNT to remaining.size.toString()),
            )
        }
        record(stored, done, now)
        if (remaining.isEmpty()) {
            complete(stored, now)
        } else {
            _state.update {
                SetupChecklistState(mode = SetupChecklistMode.CHECKLIST, remaining = remaining, done = done)
            }
        }
    }

    private fun record(stored: SetupChecklist, done: List<SetupTask>, now: Long) {
        val new = done.filter { it !in stored.doneTasks && recorded.add(it) }
        if (new.isEmpty()) return
        new.forEach { task ->
            analyticsRepository.logEvent(
                AnalyticsEvents.SETUP_STEP_COMPLETED,
                mapOf(
                    AnalyticsParams.STEP to task.key,
                    AnalyticsParams.SOURCE to if (task in tapped) SOURCE_CHECKLIST else SOURCE_ELSEWHERE,
                    AnalyticsParams.DAYS to OnboardingRules.daysSince(stored.startedAt, now).toString(),
                ),
            )
        }
        analyticsRepository.setUserProperty(AnalyticsUserProperties.SETUP_STEPS_DONE, done.size.toString())
        viewModelScope.launch { new.forEach { onboardingRepository.addDoneTask(it) } }
    }

    private fun complete(stored: SetupChecklist, now: Long) {
        if (completedLogged) return
        completedLogged = true
        analyticsRepository.logEvent(
            AnalyticsEvents.SETUP_CHECKLIST_COMPLETED,
            mapOf(
                AnalyticsParams.DAYS to OnboardingRules.daysSince(stored.startedAt, now).toString(),
                AnalyticsParams.COUNT to stored.tasks.size.toString(),
            ),
        )
        _state.update { SetupChecklistState(mode = SetupChecklistMode.HIDDEN) }
        viewModelScope.launch { onboardingRepository.completeChecklist() }
    }

    fun processAction(action: SetupChecklistAction) {
        when (action) {
            is SetupChecklistAction.PhoneState -> {
                phone.value = action
                if (reminderWanted && action.notificationsAllowed) turnOnReminder()
            }

            is SetupChecklistAction.Tap -> tap(action.task)

            SetupChecklistAction.PermissionAsked ->
                viewModelScope.launch { feedbackRepository.recordNotificationPermissionAsk() }

            is SetupChecklistAction.PermissionResult -> {
                analyticsRepository.logEvent(
                    AnalyticsEvents.NOTIFICATION_PERMISSION_RESULT,
                    mapOf(
                        AnalyticsParams.GRANTED to action.granted.toString(),
                        AnalyticsParams.SOURCE to SOURCE_SETUP_CHECKLIST,
                    ),
                )
                phone.update { it.copy(notificationsAllowed = action.granted) }
                if (action.granted) turnOnReminder() else reminderWanted = false
            }

            SetupChecklistAction.Dismiss -> {
                analyticsRepository.logEvent(
                    AnalyticsEvents.SETUP_CHECKLIST_DISMISSED,
                    mapOf(AnalyticsParams.COUNT to _state.value.done.size.toString()),
                )
                viewModelScope.launch { onboardingRepository.dismissChecklist() }
            }
        }
    }

    private fun tap(task: SetupTask) {
        if (checklist == null) return
        tapped += task
        analyticsRepository.logEvent(
            AnalyticsEvents.SETUP_STEP_TAPPED,
            mapOf(AnalyticsParams.STEP to task.key),
        )
        when (task) {
            SetupTask.FIRST_TRANSACTION -> composeNavigator.navigate(ExpenseManagerScreens.TransactionCreate(null))

            SetupTask.BUDGET -> composeNavigator.navigate(ExpenseManagerScreens.BudgetCreate(null, "MONTHLY"))

            SetupTask.BILL -> composeNavigator.navigate(
                ExpenseManagerScreens.TransactionCreate(null, repeat = RecurringFrequency.MONTHLY.name),
            )

            SetupTask.DEBT -> composeNavigator.navigate(ExpenseManagerScreens.DebtEntry(kind = "LENT"))

            SetupTask.BACKUP -> composeNavigator.navigate(ExpenseManagerScreens.AutoBackupScreen)

            // Allowed already: just switch it on. Otherwise the screen asks, or opens Settings.
            SetupTask.REMINDER -> {
                reminderWanted = true
                if (phone.value.notificationsAllowed) turnOnReminder()
            }

            // The screen asks the launcher to pin it.
            SetupTask.WIDGET -> Unit
        }
    }

    private fun turnOnReminder() {
        reminderWanted = false
        viewModelScope.launch {
            reminderTimeRepository.setNotificationPrimerShown()
            updateReminderStatusUseCase(true)
            notificationScheduler.checkAndRestartReminder()
        }
    }

    private companion object {
        const val SOURCE_CHECKLIST = "checklist"
        const val SOURCE_ELSEWHERE = "elsewhere"
        const val SOURCE_SETUP_CHECKLIST = "setup_checklist"
    }
}
