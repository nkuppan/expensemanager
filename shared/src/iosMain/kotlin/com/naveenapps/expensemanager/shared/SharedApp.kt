package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesTracker
import com.naveenapps.expensemanager.appshell.demo.DemoDataRepositoryImpl
import com.naveenapps.expensemanager.appshell.di.AppShellViewModelModule
import com.naveenapps.expensemanager.core.data.di.DispatcherModule
import com.naveenapps.expensemanager.core.data.di.IosRepositoryModule
import com.naveenapps.expensemanager.core.data.di.SharedRepositoryModule
import com.naveenapps.expensemanager.core.data.repository.export.ExportTextSource
import com.naveenapps.expensemanager.core.database.IosDatabaseRestore
import com.naveenapps.expensemanager.core.database.defaultDatabaseDirectory
import com.naveenapps.expensemanager.core.database.di.DATABASE_DIRECTORY_PROPERTY
import com.naveenapps.expensemanager.core.database.di.DatabaseModule
import com.naveenapps.expensemanager.core.datastore.di.DATASTORE_DIRECTORY_PROPERTY
import com.naveenapps.expensemanager.core.datastore.di.DataStoreScope
import com.naveenapps.expensemanager.core.datastore.di.DatastoreModule
import com.naveenapps.expensemanager.core.domain.usecase.di.UseCaseModule
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.TransactionSharingScope
import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.navigation.NavigationModule
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.notification.di.NotificationIosModule
import com.naveenapps.expensemanager.core.repository.AppRestarter
import com.naveenapps.expensemanager.core.repository.AutoBackupScheduler
import com.naveenapps.expensemanager.core.repository.DemoDataRepository
import com.naveenapps.expensemanager.core.settings.di.CoreSettingsModule
import com.naveenapps.expensemanager.core.settings.display.DateTimeDisplaySettings
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import com.naveenapps.expensemanager.feature.about.di.AboutIosModule
import com.naveenapps.expensemanager.feature.about.di.AboutSharedViewModelModule
import com.naveenapps.expensemanager.feature.account.di.AccountViewModelModule
import com.naveenapps.expensemanager.feature.analysis.di.AnalysisViewModelModule
import com.naveenapps.expensemanager.feature.budget.di.BudgetViewModelModule
import com.naveenapps.expensemanager.feature.category.di.CategorySharedViewModelModule
import com.naveenapps.expensemanager.feature.country.di.CountryViewModelModule
import com.naveenapps.expensemanager.feature.currency.di.CurrencyViewModelModule
import com.naveenapps.expensemanager.feature.dashboard.di.DashboardViewModelModule
import com.naveenapps.expensemanager.feature.debt.di.DebtViewModelModule
import com.naveenapps.expensemanager.feature.export.di.ExportViewModelModule
import com.naveenapps.expensemanager.feature.filter.di.FilterViewModelModule
import com.naveenapps.expensemanager.feature.language.di.LanguageViewModelModule
import com.naveenapps.expensemanager.feature.onboarding.di.OnboardingViewModelModule
import com.naveenapps.expensemanager.feature.reminder.di.ReminderViewModelModule
import com.naveenapps.expensemanager.feature.settings.di.SettingsViewModelModule
import com.naveenapps.expensemanager.feature.tag.di.TagViewModelModule
import com.naveenapps.expensemanager.feature.theme.di.ThemeViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.RecurringTransactionsViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionFormIosModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionFormViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionListViewModelModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

/**
 * The iOS Koin graph: the shared definitions of every data layer (OpenSpec change
 * wire-koin-for-ios, design D2/D7) and the repositories iOS implements itself; IosKoinGraphTest
 * checks that every use case resolves.
 */
internal val iosDataModules: List<Module> = listOf(
    DispatcherModule,
    DatastoreModule,
    CoreSettingsModule,
    DatabaseModule,
    SharedRepositoryModule,
    IosRepositoryModule,
    UseCaseModule,
    NotificationIosModule,
    // The export's texts are Compose resources, read here (OpenSpec change add-ios-export).
    module { single<ExportTextSource> { IosExportTextSource() } },
)

/**
 * The data layer plus the shared screens the iOS app shows (OpenSpec change
 * make-transaction-form-multiplatform, design D8): the navigator and the transaction form.
 */
internal val iosAppModules: List<Module> = iosDataModules + listOf(
    module {
        single<AppRestarter> {
            object : AppRestarter {
                override fun restart() = SharedApp.restart()
            }
        }
    },
    module {
        single { IosAutoBackupRunner(repository = get(), notifications = get(), analytics = get()) }
        // app_opened (change add-ios-app-opened).
        single { IosAppOpenTracker(analytics = get(), notifications = get()) }
        // User properties (change add-ios-user-properties).
        single {
            UserPropertiesTracker(
                platform = IosUserPropertiesPlatform(),
                analyticsRepository = get(),
                feedbackRepository = get(),
                reminderTimeRepository = get(),
                budgetRepository = get(),
                accountRepository = get(),
                themeRepository = get(),
                currencyRepository = get(),
            )
        }
        single { IosUserPropertiesRunner(tracker = get()) }
        // The Auto backup screen's schedule: the background task request (change add-ios-auto-backup).
        single<AutoBackupScheduler> {
            object : AutoBackupScheduler {
                override fun schedule(frequency: AutoBackupFrequency, replaceExisting: Boolean) = get<IosAutoBackupRunner>().reschedule()

                override fun cancel() = get<IosAutoBackupRunner>().reschedule()
            }
        }
    },
    NavigationModule,
    TransactionFormViewModelModule,
    TransactionFormIosModule,
    TransactionListViewModelModule,
    RecurringTransactionsViewModelModule,
    ReminderViewModelModule,
    OnboardingViewModelModule,
    ExportViewModelModule,
    CountryViewModelModule,
    CurrencyViewModelModule,
    // The shared app shell's screens (OpenSpec change add-shared-app-shell, D7); IosKoinGraphTest
    // checks that every view model and use case resolves on iOS.
    AppShellViewModelModule,
    AboutSharedViewModelModule,
    AboutIosModule,
    AccountViewModelModule,
    AnalysisViewModelModule,
    BudgetViewModelModule,
    CategorySharedViewModelModule,
    DashboardViewModelModule,
    DebtViewModelModule,
    FilterViewModelModule,
    LanguageViewModelModule,
    SettingsViewModelModule,
    TagViewModelModule,
    ThemeViewModelModule,
)

/** Starts the shared data layer on iOS. Swift calls [start] once at launch. */
object SharedApp {

    /** The folder [startIn] was given, kept for [restart]. */
    private var startedDirectory: String? = null
    private var startedForApp = false

    /**
     * Bumped by [restart]; `SharedScreens.app()` rebuilds the whole UI (and clears its view
     * models) for each value, and shows nothing while it is negative (the graph is down).
     */
    internal val generation = MutableStateFlow(0)

    /**
     * Firebase, set by the app before [start] when it has a GoogleService-Info.plist (OpenSpec
     * change add-ios-firebase). Null: analytics, crash flags and Remote Config are off.
     */
    var firebase: FirebaseBridge? = null

    /**
     * Settings → Developer → "Load demo data" (OpenSpec change add-ios-demo-data). The app's Debug
     * build sets it before [start] (`#if DEBUG`); App Store builds never do, so the option is hidden.
     */
    var demoDataEnabled: Boolean = false

    /** Starts Koin with the files under Application Support and seeds the default data once. */
    fun start() {
        StartupTrace.mark("start")
        startIn(directory = null)
        startedForApp = true
        startPlatformServices()
        StartupTrace.mark("platform_services_started")
    }

    /**
     * Logs due recurring entries, keeps the planned notifications current and runs automatic
     * backups (not in tests: a test binary has no app bundle, which UNUserNotificationCenter and
     * BGTaskScheduler need).
     */
    private fun startPlatformServices() {
        val koin = KoinPlatform.getKoin()
        koin.get<IosNotificationScheduler>().start()
        koin.get<IosAutoBackupRunner>().start()
        koin.get<IosAppOpenTracker>().start()
        koin.get<IosUserPropertiesRunner>().start()
    }

    /**
     * Swaps a staged restore in (OpenSpec change add-ios-backup-and-restore, design D1): the UI
     * goes away and its view models are cleared, then the graph stops (DataStore and the database
     * close), the database module swaps the staged file in as it opens it again, and the UI comes
     * back on Home. iOS apps can't restart themselves; this is the in-process equivalent.
     */
    fun restart() {
        MainScope().launch {
            val next = generation.value + 1
            generation.value = -1
            // Let the cleared view models' work stop before the database closes.
            delay(RESTART_SETTLE_MILLIS)
            stop()
            startIn(startedDirectory)
            if (startedForApp) startPlatformServices()
            generation.value = next
        }
    }

    private const val RESTART_SETTLE_MILLIS = 500L

    /** [directory] holds `datastore/` and `databases/` instead of Application Support (tests). */
    internal fun startIn(directory: String?) {
        if (KoinPlatform.getKoinOrNull() != null) return
        startedDirectory = directory
        val databaseDirectory = directory?.let { "$it/databases" } ?: defaultDatabaseDirectory()
        val restoring = IosDatabaseRestore.isPending(databaseDirectory)
        startKoin {
            if (directory != null) {
                properties(
                    mapOf(
                        DATASTORE_DIRECTORY_PROPERTY to "$directory/datastore",
                        DATABASE_DIRECTORY_PROPERTY to "$directory/databases",
                    ),
                )
            }
            modules(iosAppModules + firebaseModule(firebase) + demoDataModule(demoDataEnabled))
        }
        StartupTrace.mark("koin_started")
        // Awaited, so the first screen already sees the default categories and accounts. It is
        // also the first read of a restored database: when it fails, the previous one comes back.
        // The user's date and time formats, kept current as on Android (AppInitializer); the
        // splash waits for the first read. Bound to the settings files' scope, which stop() cancels.
        val koin = KoinPlatform.getKoin()
        DateTimeDisplaySettings.bind(
            formats = koin.get<DateTimeFormatSettingRepository>().getDateTimeFormat(),
            scope = CoroutineScope(koin.get<CoroutineScope>(DataStoreScope).coroutineContext),
        )
        try {
            runBlocking { KoinPlatform.getKoin().get<PreloadDefaultDataUseCase>().invoke() }
            StartupTrace.mark("database_ready")
            if (restoring) IosDatabaseRestore.confirmRestored(databaseDirectory)
        } catch (e: Exception) {
            if (!restoring) throw e
            stop()
            IosDatabaseRestore.rollback(databaseDirectory)
            startIn(directory)
        }
    }

    /**
     * Stops the graph and releases its files: the settings files' scope is cancelled and awaited
     * (DataStore allows one active instance per file) and the database is closed. The app never
     * stops; tests start and stop the graph several times in one process.
     */
    internal fun stop() {
        val koin = KoinPlatform.getKoinOrNull() ?: return
        koin.get<IosNotificationScheduler>().stop()
        koin.get<IosAutoBackupRunner>().stop()
        koin.get<IosAppOpenTracker>().stop()
        koin.get<IosUserPropertiesRunner>().stop()
        // The shared period query keeps reading for a few seconds after its last screen; stop it
        // before the database closes.
        runBlocking { koin.get<CoroutineScope>(TransactionSharingScope).coroutineContext.job.cancelAndJoin() }
        runBlocking { koin.get<CoroutineScope>(DataStoreScope).coroutineContext.job.cancelAndJoin() }
        // Closes the database too (its definition's onClose).
        stopKoin()
    }
}

/** The demo data loader, bound only when [enabled] (Debug builds); Settings hides it otherwise. */
private fun demoDataModule(enabled: Boolean): Module = module {
    if (enabled) single<DemoDataRepository> { DemoDataRepositoryImpl() }
}
