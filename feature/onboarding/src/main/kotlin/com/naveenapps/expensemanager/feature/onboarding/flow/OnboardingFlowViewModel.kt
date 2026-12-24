package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.PreselectCountryCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.OnboardingRules
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.UpdateReminderStatusUseCase
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.ONBOARDING_VERSION
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.model.ReminderTimeState
import com.naveenapps.expensemanager.core.model.toAccountUiModel
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.notification.NotificationScheduler
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsUserProperties
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.OnboardingRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The guided onboarding (version 2): introduction, goals, setup, notifications. */
class OnboardingFlowViewModel(
    getDefaultCurrencyUseCase: GetDefaultCurrencyUseCase,
    private val getOnboardingStatusUseCase: GetOnboardingStatusUseCase,
    private val getAllAccountsUseCase: GetAllAccountsUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val saveCurrencyUseCase: SaveCurrencyUseCase,
    private val preselectCountryCurrencyUseCase: PreselectCountryCurrencyUseCase,
    private val setOnboardingStatusUseCase: SetOnboardingStatusUseCase,
    private val updateReminderStatusUseCase: UpdateReminderStatusUseCase,
    private val onboardingRepository: OnboardingRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val feedbackRepository: FeedbackRepository,
    private val notificationScheduler: NotificationScheduler,
    private val composeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingFlowState(currency = getDefaultCurrencyUseCase()))
    val state = _state.asStateFlow()

    private var phone: OnboardingFlowAction.Start? = null
    private var notificationsAllowed = false
    private var skippedIntro = false
    private var finishing = false
    private val startedAt = now()
    private var stepShownAt = startedAt

    fun processAction(action: OnboardingFlowAction) {
        when (action) {
            is OnboardingFlowAction.Start -> start(action)

            OnboardingFlowAction.Next -> advance(METHOD_NEXT)

            OnboardingFlowAction.Back -> back()

            OnboardingFlowAction.Skip -> skip()

            is OnboardingFlowAction.ToggleGoal -> {
                _state.update {
                    val goals = if (action.goal in it.goals) it.goals - action.goal else it.goals + action.goal
                    it.copy(goals = goals)
                }
                viewModelScope.launch { onboardingRepository.setGoals(_state.value.goals) }
            }

            OnboardingFlowAction.OpenAccounts -> {
                analyticsRepository.logEvent(AnalyticsEvents.ONBOARDING_ACCOUNTS_OPENED, emptyMap())
                composeNavigator.navigate(ExpenseManagerScreens.AccountList)
            }

            OnboardingFlowAction.ShowCurrencySelection -> _state.update { it.copy(showCurrencySelection = true) }

            OnboardingFlowAction.DismissCurrencySelection -> _state.update { it.copy(showCurrencySelection = false) }

            is OnboardingFlowAction.SelectCurrency -> viewModelScope.launch {
                val currency = action.country.currency
                saveCurrencyUseCase(currency)
                analyticsRepository.logEvent(
                    AnalyticsEvents.ONBOARDING_CURRENCY_CHANGED,
                    mapOf(
                        AnalyticsParams.CURRENCY to currency.code,
                        AnalyticsParams.COUNTRY to action.country.countryCode,
                    ),
                )
            }

            OnboardingFlowAction.ShowTimePicker -> _state.update { it.copy(showTimePicker = true) }

            OnboardingFlowAction.DismissTimePicker -> _state.update { it.copy(showTimePicker = false) }

            is OnboardingFlowAction.SelectReminderTime -> {
                _state.update {
                    it.copy(reminderHour = action.hour, reminderMinute = action.minute, showTimePicker = false)
                }
                // The hour only, as the reminder settings send it.
                analyticsRepository.logEvent(
                    AnalyticsEvents.SETTING_CHANGED,
                    mapOf(
                        AnalyticsParams.TYPE to "reminder_time",
                        AnalyticsParams.METHOD to action.hour.toString(),
                    ) + sourceParam(),
                )
            }

            OnboardingFlowAction.AllowNotifications -> {
                analyticsRepository.logEvent(AnalyticsEvents.NOTIFICATION_PRIMER_ACCEPTED, sourceParam())
                viewModelScope.launch { feedbackRepository.recordNotificationPermissionAsk() }
            }

            is OnboardingFlowAction.PermissionResult -> onPermissionResult(action)

            OnboardingFlowAction.SkipNotifications -> skipNotifications()

            OnboardingFlowAction.PrivacyOpened ->
                analyticsRepository.logEvent(AnalyticsEvents.ONBOARDING_PRIVACY_OPENED, emptyMap())
        }
    }

    private fun start(action: OnboardingFlowAction.Start) {
        // The screen sends this again after a rotation or other configuration change.
        if (phone != null) return
        phone = action
        notificationsAllowed = action.notificationsAllowed
        viewModelScope.launch {
            if (getOnboardingStatusUseCase()) {
                setOnboardingStatusUseCase(true)
                composeNavigator.navigateAndClearBackStack(ExpenseManagerScreens.Home)
                return@launch
            }
            val stored = onboardingRepository.getCurrentStep().first()
            val steps = OnboardingRules.steps(action.canAskForNotifications)
            val goals = onboardingRepository.getGoals().first()
            _state.update { it.copy(steps = steps, goals = goals) }
            if (stored == null) {
                analyticsRepository.logEvent(AnalyticsEvents.INTRO_GET_STARTED, versionParam())
                analyticsRepository.setUserProperty(
                    AnalyticsUserProperties.ONBOARDING_VERSION,
                    ONBOARDING_VERSION.toString(),
                )
            } else {
                analyticsRepository.logEvent(
                    AnalyticsEvents.ONBOARDING_RESUMED,
                    mapOf(AnalyticsParams.STEP to stored.key),
                )
            }
            observeSetup()
            when {
                stored == null -> show(steps.first())

                stored in steps -> show(stored)

                // Left on the notification screen, and there is nothing to ask any more.
                else -> finish()
            }
            preselectCurrency()
        }
    }

    private fun observeSetup() {
        combine(getCurrencyUseCase(), getAllAccountsUseCase()) { currency, accounts ->
            val samples = samples(currency)
            _state.update { state ->
                state.copy(
                    currency = currency,
                    accounts = accounts.map {
                        it.toAccountUiModel(getFormattedAmountUseCase(it.amount, currency))
                    },
                    samples = samples,
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun samples(currency: Currency): SampleAmounts {
        fun format(value: Double) = getFormattedAmountUseCase(value, currency).amountString.orEmpty()
        return SampleAmounts(
            food = format(SAMPLE_FOOD),
            transport = format(SAMPLE_TRANSPORT),
            salary = format(SAMPLE_SALARY),
            spent = format(SAMPLE_FOOD + SAMPLE_TRANSPORT),
            week = format(SAMPLE_WEEK),
            budgetSpent = format(SAMPLE_BUDGET_SPENT),
            budgetLimit = format(SAMPLE_BUDGET_LIMIT),
            symbol = currency.symbol,
        )
    }

    // A fresh install starts on the user's own currency; never overrides a saved choice.
    private suspend fun preselectCurrency() {
        val detected = runCatching { preselectCountryCurrencyUseCase() }.getOrNull() ?: return
        analyticsRepository.logEvent(
            AnalyticsEvents.ONBOARDING_CURRENCY_DETECTED,
            mapOf(
                AnalyticsParams.COUNTRY to detected.country.countryCode,
                AnalyticsParams.CURRENCY to detected.country.currency.code,
                AnalyticsParams.SOURCE to detected.source,
            ),
        )
    }

    private fun show(step: OnboardingStep) {
        stepShownAt = now()
        _state.update { it.copy(step = step) }
        analyticsRepository.logEvent(
            AnalyticsEvents.ONBOARDING_STEP_VIEWED,
            mapOf(AnalyticsParams.STEP to step.key) + versionParam(),
        )
        if (step == OnboardingStep.NOTIFICATIONS) {
            analyticsRepository.logEvent(AnalyticsEvents.NOTIFICATION_PRIMER_SHOWN, sourceParam())
        }
        viewModelScope.launch { onboardingRepository.setCurrentStep(step) }
    }

    private fun logCompleted(step: OnboardingStep, method: String) {
        analyticsRepository.logEvent(
            AnalyticsEvents.ONBOARDING_STEP_COMPLETED,
            mapOf(
                AnalyticsParams.STEP to step.key,
                AnalyticsParams.METHOD to method,
                AnalyticsParams.SECONDS to secondsSince(stepShownAt),
            ),
        )
    }

    private fun advance(method: String) {
        val current = _state.value.step ?: return
        if (finishing) return
        logCompleted(current, method)
        if (current == OnboardingStep.GOALS) logGoals()
        val steps = _state.value.steps
        val next = steps.getOrNull(steps.indexOf(current) + 1)
        if (next != null) {
            show(next)
        } else {
            if (current == OnboardingStep.SETUP) {
                analyticsRepository.logEvent(
                    AnalyticsEvents.ONBOARDING_STEP_COMPLETED,
                    mapOf(
                        AnalyticsParams.STEP to OnboardingStep.NOTIFICATIONS.key,
                        AnalyticsParams.METHOD to METHOD_NOT_NEEDED,
                        AnalyticsParams.SECONDS to "0",
                    ),
                )
            }
            finish()
        }
    }

    private fun skip() {
        val current = _state.value.step ?: return
        val target = OnboardingRules.skipTarget(current) ?: return
        logCompleted(current, METHOD_SKIP)
        if (current == OnboardingStep.GOALS) {
            _state.update { it.copy(goals = emptySet()) }
            viewModelScope.launch { onboardingRepository.setGoals(emptySet()) }
            logGoals()
        } else {
            skippedIntro = true
        }
        show(target)
    }

    private fun back() {
        val current = _state.value.step ?: return
        if (finishing) return
        val steps = _state.value.steps
        val previous = steps.getOrNull(steps.indexOf(current) - 1) ?: return
        logCompleted(current, METHOD_BACK)
        show(previous)
    }

    private fun logGoals() {
        analyticsRepository.logEvent(
            AnalyticsEvents.ONBOARDING_GOALS_SELECTED,
            mapOf(
                AnalyticsParams.GOALS to goalKeys(),
                AnalyticsParams.COUNT to _state.value.goals.size.toString(),
            ),
        )
    }

    private fun goalKeys(): String = _state.value.goals
        .sortedBy { it.ordinal }
        .joinToString(",") { it.key }
        .ifEmpty { "none" }

    private fun onPermissionResult(result: OnboardingFlowAction.PermissionResult) {
        if (finishing) return
        notificationsAllowed = result.granted
        analyticsRepository.logEvent(
            AnalyticsEvents.NOTIFICATION_PERMISSION_RESULT,
            mapOf(AnalyticsParams.GRANTED to result.granted.toString()) + sourceParam(),
        )
        viewModelScope.launch {
            // Asked and answered: no second pop-up after the first expense.
            reminderTimeRepository.setNotificationPrimerShown()
            if (result.granted) {
                val state = _state.value
                reminderTimeRepository.saveReminderTime(
                    ReminderTimeState(state.reminderHour, state.reminderMinute, result.is24Hour),
                )
                updateReminderStatusUseCase(true)
                notificationScheduler.checkAndRestartReminder()
            }
            advance(METHOD_ALLOW)
        }
    }

    private fun skipNotifications() {
        if (finishing) return
        analyticsRepository.logEvent(AnalyticsEvents.NOTIFICATION_PRIMER_DISMISSED, sourceParam())
        viewModelScope.launch {
            // Counts as one dismissal, so Home's reminder banner asks only once more. The pop-up
            // after the first expense stays available (the primer isn't marked as shown).
            feedbackRepository.dismissReminderBanner(0L)
            advance(METHOD_SKIP)
        }
    }

    private fun finish() {
        if (finishing) return
        finishing = true
        viewModelScope.launch {
            val state = _state.value
            onboardingRepository.setGoals(state.goals)
            if (state.goals.isNotEmpty()) {
                settingsRepository.setDashboardOrder(OnboardingRules.homeOrder(state.goals))
            }
            val tasks = OnboardingRules.checklist(
                goals = state.goals,
                notificationsAllowed = notificationsAllowed,
                canAddWidget = phone?.canAddWidget == true,
            )
            onboardingRepository.startChecklist(tasks, now())
            analyticsRepository.logEvent(
                AnalyticsEvents.ONBOARDING_COMPLETED,
                mapOf(
                    AnalyticsParams.METHOD to if (skippedIntro) METHOD_SKIPPED_INTRO else METHOD_FULL,
                    AnalyticsParams.GOALS to goalKeys(),
                    AnalyticsParams.COUNT to state.goals.size.toString(),
                    AnalyticsParams.CURRENCY to state.currency.code,
                    AnalyticsParams.ACCOUNT_COUNT to state.accounts.size.toString(),
                    AnalyticsParams.SECONDS to secondsSince(startedAt),
                ) + versionParam(),
            )
            analyticsRepository.setUserProperty(AnalyticsUserProperties.ONBOARDING_GOALS, goalKeys())
            analyticsRepository.setUserProperty(AnalyticsUserProperties.SETUP_STEPS_DONE, "0")
            setOnboardingStatusUseCase(true)
            composeNavigator.navigateAndClearBackStack(ExpenseManagerScreens.Home)
        }
    }

    private fun now(): Long = Clock.System.now().toEpochMilliseconds()

    private fun secondsSince(millis: Long): String = ((now() - millis) / 1000).toString()

    private fun versionParam() = mapOf(AnalyticsParams.VERSION to ONBOARDING_VERSION.toString())

    private fun sourceParam() = mapOf(AnalyticsParams.SOURCE to SOURCE_ONBOARDING)

    private companion object {
        const val SOURCE_ONBOARDING = "onboarding"
        const val METHOD_NEXT = "next"
        const val METHOD_SKIP = "skip"
        const val METHOD_BACK = "back"
        const val METHOD_ALLOW = "allow"
        const val METHOD_NOT_NEEDED = "not_needed"
        const val METHOD_FULL = "full"
        const val METHOD_SKIPPED_INTRO = "skipped_intro"
        const val SAMPLE_FOOD = 120.0
        const val SAMPLE_TRANSPORT = 60.0
        const val SAMPLE_SALARY = 42_000.0
        const val SAMPLE_WEEK = 3_200.0
        const val SAMPLE_BUDGET_SPENT = 4_000.0
        const val SAMPLE_BUDGET_LIMIT = 5_000.0
    }
}
