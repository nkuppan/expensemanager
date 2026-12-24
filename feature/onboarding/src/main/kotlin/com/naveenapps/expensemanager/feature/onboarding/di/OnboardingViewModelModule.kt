package com.naveenapps.expensemanager.feature.onboarding.di

import com.naveenapps.expensemanager.feature.onboarding.OnboardingViewModel
import com.naveenapps.expensemanager.feature.onboarding.flow.OnboardingFlowViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val OnboardingViewModelModule = module {
    viewModel {
        OnboardingViewModel(
            getOnboardingStatusUseCase = get(),
            getAllAccountsUseCase = get(),
            getDefaultCurrencyUseCase = get(),
            preselectCountryCurrencyUseCase = get(),
            getCurrencyUseCase = get(),
            saveCurrencyUseCase = get(),
            addAccountUseCase = get(),
            deleteAccountUseCase = get(),
            setOnboardingStatusUseCase = get(),
            getAccountUiModelUseCase = get(),
            composeNavigator = get(),
            analyticsRepository = get(),
        )
    }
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
