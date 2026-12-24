package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.appshell.di.AppShellViewModelModule
import com.naveenapps.expensemanager.core.data.di.DispatcherModule
import com.naveenapps.expensemanager.core.data.di.IosRepositoryModule
import com.naveenapps.expensemanager.core.data.di.SharedRepositoryModule
import com.naveenapps.expensemanager.core.database.di.DATABASE_DIRECTORY_PROPERTY
import com.naveenapps.expensemanager.core.database.di.DatabaseModule
import com.naveenapps.expensemanager.core.datastore.di.DATASTORE_DIRECTORY_PROPERTY
import com.naveenapps.expensemanager.core.datastore.di.DataStoreScope
import com.naveenapps.expensemanager.core.datastore.di.DatastoreModule
import com.naveenapps.expensemanager.core.domain.usecase.di.UseCaseModule
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.TransactionSharingScope
import com.naveenapps.expensemanager.core.navigation.NavigationModule
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.notification.di.NotificationIosModule
import com.naveenapps.expensemanager.core.settings.di.CoreSettingsModule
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
import com.naveenapps.expensemanager.feature.filter.di.FilterViewModelModule
import com.naveenapps.expensemanager.feature.language.di.LanguageViewModelModule
import com.naveenapps.expensemanager.feature.onboarding.di.OnboardingViewModelModule
import com.naveenapps.expensemanager.feature.reminder.di.ReminderViewModelModule
import com.naveenapps.expensemanager.feature.settings.di.SettingsViewModelModule
import com.naveenapps.expensemanager.feature.theme.di.ThemeViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.RecurringTransactionsViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionFormIosModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionFormViewModelModule
import com.naveenapps.expensemanager.feature.transaction.di.TransactionListViewModelModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.mp.KoinPlatform

/**
 * The iOS Koin graph: the shared definitions of every data layer (OpenSpec change
 * wire-koin-for-ios, design D2/D7) and the repositories iOS implements itself. Use cases that
 * need a repository iOS doesn't have yet (locale, theme, export) are registered but don't resolve; IosKoinGraphTest
 * lists the ones that must.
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
)

/**
 * The data layer plus the shared screens the smoke app shows (OpenSpec change
 * make-transaction-form-multiplatform, design D8): the navigator and the transaction form.
 */
internal val iosAppModules: List<Module> = iosDataModules + listOf(
    NavigationModule,
    TransactionFormViewModelModule,
    TransactionFormIosModule,
    TransactionListViewModelModule,
    RecurringTransactionsViewModelModule,
    ReminderViewModelModule,
    OnboardingViewModelModule,
    CountryViewModelModule,
    CurrencyViewModelModule,
    // The shared app shell's screens (OpenSpec change add-shared-app-shell, D7). Some of their
    // view models need repositories iOS doesn't have yet (theme, locale, export, …): opening those
    // screens fails until Phase 4; IosKoinGraphTest pins the ones that resolve.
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
    ThemeViewModelModule,
)

/** Starts the shared data layer on iOS. Swift calls [start] once at launch. */
object SharedApp {

    /** Starts Koin with the files under Application Support and seeds the default data once. */
    fun start() {
        startIn(directory = null)
        // Logs due recurring entries and keeps the planned notifications current (not in tests:
        // a test binary has no app bundle, which UNUserNotificationCenter needs).
        KoinPlatform.getKoin().get<IosNotificationScheduler>().start()
    }

    /** [directory] holds `datastore/` and `databases/` instead of Application Support (tests). */
    internal fun startIn(directory: String?) {
        if (KoinPlatform.getKoinOrNull() != null) return
        startKoin {
            if (directory != null) {
                properties(
                    mapOf(
                        DATASTORE_DIRECTORY_PROPERTY to "$directory/datastore",
                        DATABASE_DIRECTORY_PROPERTY to "$directory/databases",
                    ),
                )
            }
            modules(iosAppModules)
        }
        // Awaited, so the first screen already sees the default categories and accounts.
        runBlocking { KoinPlatform.getKoin().get<PreloadDefaultDataUseCase>().invoke() }
    }

    /**
     * Stops the graph and releases its files: the settings files' scope is cancelled and awaited
     * (DataStore allows one active instance per file) and the database is closed. The app never
     * stops; tests start and stop the graph several times in one process.
     */
    internal fun stop() {
        val koin = KoinPlatform.getKoinOrNull() ?: return
        koin.get<IosNotificationScheduler>().stop()
        // The shared period query keeps reading for a few seconds after its last screen; stop it
        // before the database closes.
        runBlocking { koin.get<CoroutineScope>(TransactionSharingScope).coroutineContext.job.cancelAndJoin() }
        runBlocking { koin.get<CoroutineScope>(DataStoreScope).coroutineContext.job.cancelAndJoin() }
        // Closes the database too (its definition's onClose).
        stopKoin()
    }
}
