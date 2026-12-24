package com.naveenapps.expensemanager.appshell.di

import com.naveenapps.expensemanager.appshell.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The shell's view models (Home). Android's ViewModelModule and iOS's graph include it. */
val AppShellViewModelModule = module {
    viewModel {
        HomeViewModel(
            updateReminderStatusUseCase = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
            reminderTimeRepository = get(),
            feedbackRepository = get(),
            appComposeNavigator = get(),
            settingsRepository = get(),
        )
    }
}
