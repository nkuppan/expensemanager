package com.naveenapps.expensemanager.appshell

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import com.naveenapps.expensemanager.feature.about.AboutScreen
import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicenseDetailScreen
import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicensesScreen
import com.naveenapps.expensemanager.feature.account.create.AccountCreateScreen
import com.naveenapps.expensemanager.feature.account.list.AccountListScreen
import com.naveenapps.expensemanager.feature.account.reorder.AccountReOrderScreen
import com.naveenapps.expensemanager.feature.analysis.AnalysisScreen
import com.naveenapps.expensemanager.feature.budget.create.BudgetCreateScreen
import com.naveenapps.expensemanager.feature.budget.details.BudgetDetailScreen
import com.naveenapps.expensemanager.feature.budget.list.BudgetListScreen
import com.naveenapps.expensemanager.feature.category.create.CategoryCreateScreen
import com.naveenapps.expensemanager.feature.category.details.CategoryDetailScreen
import com.naveenapps.expensemanager.feature.category.list.CategoryListScreen
import com.naveenapps.expensemanager.feature.category.transaction.CategoryTransactionTabScreen
import com.naveenapps.expensemanager.feature.currency.CurrencyCustomiseScreen
import com.naveenapps.expensemanager.feature.dashboard.customise.DashboardReOrderScreen
import com.naveenapps.expensemanager.feature.dashboard.notifications.NotificationCentreScreen
import com.naveenapps.expensemanager.feature.debt.entry.DebtEntryScreen
import com.naveenapps.expensemanager.feature.debt.list.DebtListScreen
import com.naveenapps.expensemanager.feature.debt.person.DebtPersonScreen
import com.naveenapps.expensemanager.feature.export.ExportScreen
import com.naveenapps.expensemanager.feature.onboarding.flow.OnboardingFlowScreen
import com.naveenapps.expensemanager.feature.reminder.ReminderScreen
import com.naveenapps.expensemanager.feature.settings.SettingsScreen
import com.naveenapps.expensemanager.feature.settings.advanced.AdvancedSettingsScreen
import com.naveenapps.expensemanager.feature.settings.autobackup.AutoBackupScreen
import com.naveenapps.expensemanager.feature.settings.restore.RestoreScreen
import com.naveenapps.expensemanager.feature.tag.TagListScreen
import com.naveenapps.expensemanager.feature.transaction.list.TransactionListScreen
import com.naveenapps.expensemanager.feature.transaction.recurring.RecurringTransactionsScreen
import com.naveenapps.expensemanager.feature.transaction.recurring.edit.RecurringTransactionEditScreen
import kotlin.reflect.KClass

/** Every route of the app: the shared ones ([SHARED_ROUTES]) and [platform]'s ([PLATFORM_ROUTES]). */
fun NavGraphBuilder.appDestinations(
    componentProvider: ActivityComponentProvider,
    platform: PlatformShell,
) {
    sharedDestinations(componentProvider, platform)
    with(platform) { platformDestinations(componentProvider) }
}

/** Registers every route whose screen is shared code ([SHARED_ROUTES]). */
internal fun NavGraphBuilder.sharedDestinations(
    componentProvider: ActivityComponentProvider,
    platform: PlatformShell,
) {
    composable<ExpenseManagerScreens.Home> {
        HomeScreen(platform)
    }
    composable<ExpenseManagerScreens.CategoryList> {
        CategoryListScreen()
    }
    composable<ExpenseManagerScreens.CategoryCreate> {
        CategoryCreateScreen()
    }
    composable<ExpenseManagerScreens.CategoryDetails> {
        CategoryDetailScreen()
    }
    composable<ExpenseManagerScreens.TagList> {
        TagListScreen()
    }
    composable<ExpenseManagerScreens.DebtList> {
        DebtListScreen()
    }
    composable<ExpenseManagerScreens.DebtPerson> {
        DebtPersonScreen()
    }
    composable<ExpenseManagerScreens.DebtEntry> {
        DebtEntryScreen()
    }
    composable<ExpenseManagerScreens.AccountList> {
        AccountListScreen()
    }
    composable<ExpenseManagerScreens.AccountCreate> {
        AccountCreateScreen()
    }
    composable<ExpenseManagerScreens.BudgetList> {
        BudgetListScreen()
    }
    composable<ExpenseManagerScreens.BudgetCreate> {
        BudgetCreateScreen()
    }
    composable<ExpenseManagerScreens.Settings> {
        SettingsScreen(shareRepository = componentProvider.getShareRepository())
    }
    composable<ExpenseManagerScreens.CurrencyCustomiseScreen> {
        CurrencyCustomiseScreen()
    }
    composable<ExpenseManagerScreens.AboutUsScreen> {
        AboutScreen(componentProvider.getShareRepository())
    }
    composable<ExpenseManagerScreens.OpenSourceLicenses> {
        OpenSourceLicensesScreen()
    }
    composable<ExpenseManagerScreens.OpenSourceLicenseDetail> {
        OpenSourceLicenseDetailScreen()
    }
    composable<ExpenseManagerScreens.AdvancedSettingsScreen> {
        AdvancedSettingsScreen()
    }
    composable<ExpenseManagerScreens.AccountReOrderScreen> {
        AccountReOrderScreen()
    }
    composable<ExpenseManagerScreens.DashboardReOrder> {
        DashboardReOrderScreen()
    }
    composable<ExpenseManagerScreens.NotificationCentre> {
        NotificationCentreScreen()
    }
    composable<ExpenseManagerScreens.CategoryTransaction> {
        CategoryTransactionTabScreen()
    }
    composable<ExpenseManagerScreens.AnalysisScreen> {
        AnalysisScreen()
    }
    composable<ExpenseManagerScreens.RecurringTransactions> {
        RecurringTransactionsScreen()
    }
    composable<ExpenseManagerScreens.RecurringTransactionEdit> {
        RecurringTransactionEditScreen()
    }
    composable<ExpenseManagerScreens.BudgetDetails> {
        BudgetDetailScreen()
    }
    composable<ExpenseManagerScreens.TransactionList> {
        TransactionListScreen(showBackNavigationIcon = true)
    }
    composable<ExpenseManagerScreens.ReminderScreen> {
        ReminderScreen()
    }
    composable<ExpenseManagerScreens.Onboarding> {
        OnboardingFlowScreen(componentProvider.getShareRepository())
    }
    composable<ExpenseManagerScreens.ExportScreen> {
        ExportScreen()
    }
    composable<ExpenseManagerScreens.RestoreScreen> {
        RestoreScreen()
    }
    composable<ExpenseManagerScreens.AutoBackupScreen> {
        AutoBackupScreen()
    }
}

/** Routes registered by [App] itself. */
val SHARED_ROUTES: List<KClass<out ExpenseManagerScreens>> = listOf(
    ExpenseManagerScreens.Home::class,
    ExpenseManagerScreens.CategoryList::class,
    ExpenseManagerScreens.CategoryCreate::class,
    ExpenseManagerScreens.CategoryDetails::class,
    ExpenseManagerScreens.TagList::class,
    ExpenseManagerScreens.DebtList::class,
    ExpenseManagerScreens.DebtPerson::class,
    ExpenseManagerScreens.DebtEntry::class,
    ExpenseManagerScreens.AccountList::class,
    ExpenseManagerScreens.AccountCreate::class,
    ExpenseManagerScreens.BudgetList::class,
    ExpenseManagerScreens.BudgetCreate::class,
    ExpenseManagerScreens.Settings::class,
    ExpenseManagerScreens.CurrencyCustomiseScreen::class,
    ExpenseManagerScreens.AboutUsScreen::class,
    ExpenseManagerScreens.OpenSourceLicenses::class,
    ExpenseManagerScreens.OpenSourceLicenseDetail::class,
    ExpenseManagerScreens.AdvancedSettingsScreen::class,
    ExpenseManagerScreens.AccountReOrderScreen::class,
    ExpenseManagerScreens.DashboardReOrder::class,
    ExpenseManagerScreens.NotificationCentre::class,
    ExpenseManagerScreens.TransactionList::class,
    ExpenseManagerScreens.CategoryTransaction::class,
    ExpenseManagerScreens.AnalysisScreen::class,
    ExpenseManagerScreens.RecurringTransactions::class,
    ExpenseManagerScreens.RecurringTransactionEdit::class,
    ExpenseManagerScreens.BudgetDetails::class,
    ExpenseManagerScreens.ReminderScreen::class,
    ExpenseManagerScreens.Onboarding::class,
    ExpenseManagerScreens.ExportScreen::class,
    ExpenseManagerScreens.RestoreScreen::class,
    ExpenseManagerScreens.AutoBackupScreen::class,
)

/** Routes each [PlatformShell] registers: their screens are still platform code. */
val PLATFORM_ROUTES: List<KClass<out ExpenseManagerScreens>> = listOf(
    ExpenseManagerScreens.TransactionCreate::class,
)
