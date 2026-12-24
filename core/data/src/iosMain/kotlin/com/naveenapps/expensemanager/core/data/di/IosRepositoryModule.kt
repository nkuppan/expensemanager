package com.naveenapps.expensemanager.core.data.di

import com.naveenapps.expensemanager.core.data.repository.AppInstallInfo
import com.naveenapps.expensemanager.core.data.repository.COUNTRIES_JSON
import com.naveenapps.expensemanager.core.data.repository.CalendarWeeksRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CountryRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.IosAnalyticsRepository
import com.naveenapps.expensemanager.core.data.repository.IosAppInstallInfo
import com.naveenapps.expensemanager.core.data.repository.IosAutoBackupRepository
import com.naveenapps.expensemanager.core.data.repository.IosContactRepository
import com.naveenapps.expensemanager.core.data.repository.IosDevicePropertyRepository
import com.naveenapps.expensemanager.core.data.repository.IosImageStorageRepository
import com.naveenapps.expensemanager.core.data.repository.IosLocaleRepository
import com.naveenapps.expensemanager.core.data.repository.IosSharedReceiptRepository
import com.naveenapps.expensemanager.core.data.repository.IosThemeRepository
import com.naveenapps.expensemanager.core.data.repository.iosWeekRules
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.CalendarWeeksRepository
import com.naveenapps.expensemanager.core.repository.ContactRepository
import com.naveenapps.expensemanager.core.repository.CountryRepository
import com.naveenapps.expensemanager.core.repository.DevicePropertyRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.LocaleRepository
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import com.naveenapps.expensemanager.core.repository.ThemeRepository
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * The repositories iOS implements itself (OpenSpec change add-ios-platform-repositories, design
 * D4): countries from the generated constant, week counts with NSCalendar's rules, device details;
 * and placeholders for Android-only services (make-transaction-form-multiplatform, D6).
 */
val IosRepositoryModule = module {
    // Unknown keys are ignored, as on Android (AppModule).
    single { Json { ignoreUnknownKeys = true } }
    single<CountryRepository> {
        CountryRepositoryImpl(
            json = get(),
            dispatchers = get(),
            readJson = { COUNTRIES_JSON },
        )
    }
    single<CalendarWeeksRepository> { CalendarWeeksRepositoryImpl(rules = { iosWeekRules() }) }
    single<DevicePropertyRepository> { IosDevicePropertyRepository() }

    // Placeholders until Phase 4 (OpenSpec change make-transaction-form-multiplatform, design D6),
    // so the shared transaction form resolves.
    single<AnalyticsRepository> { IosAnalyticsRepository() }
    single<AppInstallInfo> { IosAppInstallInfo() }
    single<SharedReceiptRepository> { IosSharedReceiptRepository() }
    single<ImageStorageRepository> { IosImageStorageRepository() }
    single<AutoBackupRepository> { IosAutoBackupRepository() }
    single<ThemeRepository> { IosThemeRepository(get()) }
    single<LocaleRepository> { IosLocaleRepository(get()) }
    single<ContactRepository> { IosContactRepository() }
}
