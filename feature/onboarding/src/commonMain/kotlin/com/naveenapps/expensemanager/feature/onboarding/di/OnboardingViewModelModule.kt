package com.naveenapps.expensemanager.feature.onboarding.di

import com.naveenapps.expensemanager.feature.onboarding.flow.OnboardingFlowViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val OnboardingViewModelModule = module {
    viewModel {
        OnboardingFlowViewModel(
            getDefaultCurrencyUseCase = get(),
            getOnboardingStatusUseCase = get(),
            getAllAccountsUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            saveCurrencyUseCase = get(),
            preselectCountryCurrencyUseCase = get(),
            setOnboardingStatusUseCase = get(),
            updateReminderStatusUseCase = get(),
            onboardingRepository = get(),
            settingsRepository = get(),
            reminderTimeRepository = get(),
            feedbackRepository = get(),
            notificationScheduler = get(),
            composeNavigator = get(),
            analyticsRepository = get(),
        )
    }
}
