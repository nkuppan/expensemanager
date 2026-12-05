package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.OnboardingStep

@Stable
data class OnboardingFlowState(
    val currency: Currency,
    /** Null until the stored step has loaded; nothing is drawn before that. */
    val step: OnboardingStep? = null,
    val steps: List<OnboardingStep> = OnboardingStep.entries,
    val goals: Set<OnboardingGoal> = emptySet(),
    val accounts: List<AccountUiModel> = emptyList(),
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
    val showCurrencySelection: Boolean = false,
    val showTimePicker: Boolean = false,
    val samples: SampleAmounts = SampleAmounts(),
)

/** The made-up amounts of the onboarding animations, formatted in the user's currency. */
@Stable
data class SampleAmounts(
    val food: String = "",
    val transport: String = "",
    val salary: String = "",
    val spent: String = "",
    /** For the example notifications: a week's spending and a budget nearly used up. */
    val week: String = "",
    val budgetSpent: String = "",
    val budgetLimit: String = "",
    /** The currency's symbol, for the coins. */
    val symbol: String = "",
)
