package com.naveenapps.expensemanager.feature.settings.di

import com.naveenapps.expensemanager.feature.settings.SettingsViewModel
import com.naveenapps.expensemanager.feature.settings.advanced.AdvancedSettingsViewModel
import com.naveenapps.expensemanager.feature.settings.autobackup.AutoBackupViewModel
import com.naveenapps.expensemanager.feature.settings.currencyapi.CurrencyApiProfileViewModel
import com.naveenapps.expensemanager.feature.settings.exchangemethod.ExchangeMethodViewModel
import com.naveenapps.expensemanager.feature.settings.restore.RestoreViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val SettingsViewModelModule = module {
    viewModel {
        SettingsViewModel(
            getDefaultCurrencyUseCase = get(),
            getCurrencyUseCase = get(),
            getCurrentThemeUseCase = get(),
            getCurrentLocaleUseCase = get(),
            settingsRepository = get(),
            dateTimeFormatSettingRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
            // Only bound in debug builds.
            demoDataRepository = getOrNull(),
        )
    }
    viewModel {
        AutoBackupViewModel(
            autoBackupRepository = get(),
            autoBackupScheduler = get(),
            cloudBackupRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        RestoreViewModel(
            autoBackupRepository = get(),
            backupRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
            setRestoreCurrencyUseCase = get(),
        )
    }
    viewModel {
        AdvancedSettingsViewModel(
            getAllAccountsUseCase = get(),
            getAllCategoryUseCase = get(),
            appComposeNavigator = get(),
            settingsRepository = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        ExchangeMethodViewModel(
            exchangeRateRepository = get(),
            saveStaticExchangeRateUseCase = get(),
            getCurrencyApiProfileUseCase = get(),
            getAllAccountsUseCase = get(),
            getCurrencyUseCase = get(),
            numberFormatRepository = get(),
            appComposeNavigator = get(),
        )
    }
    viewModel {
        CurrencyApiProfileViewModel(
            getCurrencyApiProfileUseCase = get(),
            saveCurrencyApiProfileUseCase = get(),
            appComposeNavigator = get(),
        )
    }
}
