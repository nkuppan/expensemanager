package com.naveenapps.expensemanager.core.data.di

import com.naveenapps.expensemanager.core.data.firebase.IosAnalyticsRepository
import com.naveenapps.expensemanager.core.data.firebase.IosFirebaseSettingsRepository
import com.naveenapps.expensemanager.core.data.repository.AppInstallInfo
import com.naveenapps.expensemanager.core.data.repository.COUNTRIES_JSON
import com.naveenapps.expensemanager.core.data.repository.CalendarWeeksRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CountryRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.IosAppInstallInfo
import com.naveenapps.expensemanager.core.data.repository.IosAutoBackupRepository
import com.naveenapps.expensemanager.core.data.repository.IosBackupRepository
import com.naveenapps.expensemanager.core.data.repository.IosContactRepository
import com.naveenapps.expensemanager.core.data.repository.IosDevicePropertyRepository
import com.naveenapps.expensemanager.core.data.repository.IosImageStorageRepository
import com.naveenapps.expensemanager.core.data.repository.IosLocaleRepository
import com.naveenapps.expensemanager.core.data.repository.IosShareRepository
import com.naveenapps.expensemanager.core.data.repository.IosSharedReceiptRepository
import com.naveenapps.expensemanager.core.data.repository.IosThemeRepository
import com.naveenapps.expensemanager.core.data.repository.export.IosExportRepository
import com.naveenapps.expensemanager.core.data.repository.iosWeekRules
import com.naveenapps.expensemanager.core.database.defaultDatabaseDirectory
import com.naveenapps.expensemanager.core.database.di.DATABASE_DIRECTORY_PROPERTY
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.BackupRepository
import com.naveenapps.expensemanager.core.repository.CalendarWeeksRepository
import com.naveenapps.expensemanager.core.repository.ContactRepository
import com.naveenapps.expensemanager.core.repository.CountryRepository
import com.naveenapps.expensemanager.core.repository.DevicePropertyRepository
import com.naveenapps.expensemanager.core.repository.ExportRepository
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.LocaleRepository
import com.naveenapps.expensemanager.core.repository.ShareRepository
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
    // Firebase through the sinks `:shared` registers when the app has a GoogleService-Info.plist
    // (OpenSpec change add-ios-firebase); none in tests, so nothing is sent.
    single<AnalyticsRepository> { IosAnalyticsRepository(getOrNull()) }
    single<AppInstallInfo> { IosAppInstallInfo(getOrNull()) }
    single<FirebaseSettingsRepository> { IosFirebaseSettingsRepository(getOrNull()) }
    single<ShareRepository> { IosShareRepository(firebaseSettingsRepository = get()) }
    // The texts come from :shared (Compose resources), which registers the ExportTextSource.
    single<ExportRepository> { IosExportRepository(dispatchers = get(), textSource = get()) }
    // The database folder (a test's, or Application Support/databases); images live next to it.
    single<BackupRepository> {
        val databaseDirectory: String = getPropertyOrNull(DATABASE_DIRECTORY_PROPERTY) ?: defaultDatabaseDirectory()
        IosBackupRepository(
            database = get(),
            dispatchers = get(),
            databaseDirectory = databaseDirectory,
            filesDirectory = databaseDirectory.substringBeforeLast('/'),
        )
    }
    single<SharedReceiptRepository> { IosSharedReceiptRepository() }
    // Next to the database folder (Application Support), where backups read the image folders.
    single<ImageStorageRepository> {
        val databaseDirectory: String = getPropertyOrNull(DATABASE_DIRECTORY_PROPERTY) ?: defaultDatabaseDirectory()
        IosImageStorageRepository(filesDirectory = databaseDirectory.substringBeforeLast('/'))
    }
    // Documents/Backups (visible in Files); a test's folder when the database is in one.
    single {
        val testDirectory: String? = getPropertyOrNull(DATABASE_DIRECTORY_PROPERTY)
        IosAutoBackupRepository(
            dataStore = get(),
            backupRepository = get(),
            dispatchers = get(),
            directory = testDirectory?.substringBeforeLast('/')?.let { "$it/Backups" } ?: defaultBackupsDirectory(),
        )
    }
    single<AutoBackupRepository> { get<IosAutoBackupRepository>() }
    single<com.naveenapps.expensemanager.core.repository.CloudBackupRepository> { com.naveenapps.expensemanager.core.data.repository.IosCloudBackupRepository() }
    single<ThemeRepository> { IosThemeRepository(get()) }
    single<LocaleRepository> { IosLocaleRepository(get()) }
    single<ContactRepository> { IosContactRepository() }
}

/** `Documents/Backups`: the app's folder in the Files app (OpenSpec change add-ios-auto-backup). */
@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
private fun defaultBackupsDirectory(): String {
    val documents = platform.Foundation.NSFileManager.defaultManager.URLForDirectory(
        directory = platform.Foundation.NSDocumentDirectory,
        inDomain = platform.Foundation.NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(documents?.path) { "No Documents directory" } + "/Backups"
}
