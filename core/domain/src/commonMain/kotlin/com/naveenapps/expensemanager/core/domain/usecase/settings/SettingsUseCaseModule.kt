package com.naveenapps.expensemanager.core.domain.usecase.settings

import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.FormatAmountInCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.PreselectCountryCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SetRestoreCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.ConvertAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.FetchLatestExchangeRatesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.GetCurrencyApiProfileUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.GetCurrentExchangeRateUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.SaveCurrencyApiProfileUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.SaveStaticExchangeRateUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.export.ExportFileUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.ApplyLocaleUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.GetCurrentLocaleUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.GetLocalesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.SaveLocaleUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetPreloadStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetPreloadStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.GetReminderStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.GetReminderTimeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.SaveReminderTimeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.reminder.UpdateReminderStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.ApplyThemeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetThemesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.SaveThemeUseCase
import org.koin.dsl.module

val SettingsUseCaseModule = module {
    // Currency
    single { GetCurrencyUseCase(repository = get(), countryRepository = get()) }
    single { GetDefaultCurrencyUseCase(get()) }
    single { GetFormattedAmountUseCase(get()) }
    single { SaveCurrencyUseCase(get()) }
    single { SetRestoreCurrencyUseCase(get()) }
    single { FormatAmountInCurrencyUseCase(countryRepository = get(), currencyRepository = get()) }
    single {
        PreselectCountryCurrencyUseCase(
            currencyRepository = get(),
            countryRepository = get(),
            devicePropertyRepository = get(),
            saveCurrencyUseCase = get(),
        )
    }

    // Currency API profile
    single { GetCurrencyApiProfileUseCase(get()) }
    single { SaveCurrencyApiProfileUseCase(get()) }
    single { FetchLatestExchangeRatesUseCase(get()) }
    single { ConvertAmountUseCase(get(), get()) }
    single { GetCurrentExchangeRateUseCase(get()) }
    single { SaveStaticExchangeRateUseCase(get()) }

    // Export
    single {
        ExportFileUseCase(
            exportRepository = get(),
            getExportTransactionsUseCase = get(),
        )
    }

    // Onboarding
    single { GetOnboardingStatusUseCase(get()) }
    single { GetPreloadStatusUseCase(get()) }
    single { SetOnboardingStatusUseCase(get()) }
    single { SetPreloadStatusUseCase(get()) }
    single {
        PreloadDefaultDataUseCase(
            getPreloadStatusUseCase = get(),
            setPreloadStatusUseCase = get(),
            addCategoryUseCase = get(),
            addAccountUseCase = get(),
            getCurrencyUseCase = get(),
        )
    }

    // Reminder
    single { GetReminderStatusUseCase(get()) }
    single { GetReminderTimeUseCase(get()) }
    single { SaveReminderTimeUseCase(get()) }
    single { UpdateReminderStatusUseCase(get()) }

    // Theme
    single { GetCurrentThemeUseCase(get()) }
    single { GetThemesUseCase(get()) }
    single { SaveThemeUseCase(get()) }
    single { ApplyThemeUseCase(get()) }

    // Locale
    single { GetCurrentLocaleUseCase(get()) }
    single { GetLocalesUseCase(get()) }
    single { SaveLocaleUseCase(get()) }
    single { ApplyLocaleUseCase(get()) }
}
