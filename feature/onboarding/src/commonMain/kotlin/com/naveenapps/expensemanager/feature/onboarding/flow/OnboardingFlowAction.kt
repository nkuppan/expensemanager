package com.naveenapps.expensemanager.feature.onboarding.flow

import com.naveenapps.expensemanager.core.model.Country
import com.naveenapps.expensemanager.core.model.OnboardingGoal

sealed class OnboardingFlowAction {

    /**
     * Sent once the screen knows the phone: whether there is a notification prompt to show
     * (Android 13+, not yet allowed), whether notifications are allowed, and whether the
     * launcher can pin the widget.
     */
    data class Start(
        val canAskForNotifications: Boolean,
        val notificationsAllowed: Boolean,
        val canAddWidget: Boolean,
    ) : OnboardingFlowAction()

    data object Next : OnboardingFlowAction()

    data object Back : OnboardingFlowAction()

    data object Skip : OnboardingFlowAction()

    data class ToggleGoal(val goal: OnboardingGoal) : OnboardingFlowAction()

    data object OpenAccounts : OnboardingFlowAction()

    data object ShowCurrencySelection : OnboardingFlowAction()

    data object DismissCurrencySelection : OnboardingFlowAction()

    data class SelectCurrency(val country: Country) : OnboardingFlowAction()

    data object ShowTimePicker : OnboardingFlowAction()

    data object DismissTimePicker : OnboardingFlowAction()

    data class SelectReminderTime(val hour: Int, val minute: Int) : OnboardingFlowAction()

    /** "Allow notifications" tapped; the screen shows the system prompt. */
    data object AllowNotifications : OnboardingFlowAction()

    data class PermissionResult(val granted: Boolean, val is24Hour: Boolean) : OnboardingFlowAction()

    data object SkipNotifications : OnboardingFlowAction()

    data object PrivacyOpened : OnboardingFlowAction()
}
