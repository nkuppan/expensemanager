package com.naveenapps.expensemanager.core.data.di

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.naveenapps.expensemanager.core.data.repository.AnalyticsRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.AutoBackupRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.BackupRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CalendarWeeksRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CloudBackupRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ContactRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CountryRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.DevicePropertyRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ExportRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.FeedbackRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.FirebaseSettingsRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ImageStorageRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.LocaleRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ShareRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.SharedReceiptRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ThemeRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.VersionCheckerRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.androidWeekRules
import com.naveenapps.expensemanager.core.data.repository.export.CsvExportStrategy
import com.naveenapps.expensemanager.core.data.repository.export.PdfExportStrategy
import com.naveenapps.expensemanager.core.data.utils.convertFileToString
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.BackupRepository
import com.naveenapps.expensemanager.core.repository.CalendarWeeksRepository
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import com.naveenapps.expensemanager.core.repository.ContactRepository
import com.naveenapps.expensemanager.core.repository.CountryRepository
import com.naveenapps.expensemanager.core.repository.DevicePropertyRepository
import com.naveenapps.expensemanager.core.repository.ExportRepository
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.LocaleRepository
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import com.naveenapps.expensemanager.core.repository.ThemeRepository
import com.naveenapps.expensemanager.core.repository.VersionCheckerRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val RepositoryModule = module {
    // The repositories shared with iOS (OpenSpec change wire-koin-for-ios); the rest are Android.
    includes(SharedRepositoryModule)

    single<CalendarWeeksRepository> { CalendarWeeksRepositoryImpl(rules = { androidWeekRules() }) }
    single<BackupRepository> {
        BackupRepositoryImpl(
            context = androidContext(),
            database = get(),
            dispatchers = get(),
        )
    }
    single<CloudBackupRepository> {
        CloudBackupRepositoryImpl(
            context = androidContext(),
            backupRepository = get(),
            dispatchers = get(),
        )
    }
    single<AutoBackupRepository> {
        AutoBackupRepositoryImpl(
            context = androidContext(),
            dataStore = get(),
            backupRepository = get(),
            dispatchers = get(),
        )
    }
    single<ThemeRepository> {
        ThemeRepositoryImpl(
            dataStore = get(),
            versionCheckerRepository = get(),
            dispatchers = get(),
        )
    }
    single<LocaleRepository> {
        LocaleRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<AnalyticsRepository> {
        AnalyticsRepositoryImpl(
            firebaseAnalytics = runCatching { getOrNull<FirebaseAnalytics>() }.getOrNull(),
        )
    }
    single<CountryRepository> {
        val context = androidContext()
        CountryRepositoryImpl(
            json = get(),
            dispatchers = get(),
            readJson = { context.convertFileToString(fileName = "countries.json") },
        )
    }
    single<DevicePropertyRepository> { DevicePropertyRepositoryImpl(androidContext()) }
    single<FeedbackRepository> {
        FeedbackRepositoryImpl(
            context = androidContext(),
            feedbackDataStore = get(),
            firebaseCrashlytics = runCatching { getOrNull<FirebaseCrashlytics>() }.getOrNull(),
        )
    }
    single<FirebaseSettingsRepository> {
        FirebaseSettingsRepositoryImpl(
            firebaseRemoteConfig = runCatching { getOrNull<FirebaseRemoteConfig>() }.getOrNull(),
        )
    }
    single<ImageStorageRepository> { ImageStorageRepositoryImpl(context = androidContext()) }
    single<ContactRepository> { ContactRepositoryImpl(context = androidContext()) }
    single<SharedReceiptRepository> { SharedReceiptRepositoryImpl() }
    single<VersionCheckerRepository> { VersionCheckerRepositoryImpl() }

    single<ExportRepository> {
        ExportRepositoryImpl(
            dispatchers = get(),
            strategies = listOf(
                CsvExportStrategy(context = androidContext()),
                PdfExportStrategy(context = androidContext()),
            ),
        )
    }
    single<ShareRepository> {
        ShareRepositoryImpl(
            context = androidContext(),
            firebaseSettingsRepository = get(),
        )
    }
}
