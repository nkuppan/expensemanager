package com.naveenapps.expensemanager.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.naveenapps.expensemanager.appshell.HomeScreenBottomBarItems
import com.naveenapps.expensemanager.appshell.HomeViewModel
import com.naveenapps.expensemanager.appshell.PlatformShell
import com.naveenapps.expensemanager.appshell.ReminderPrimerOverlay
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import com.naveenapps.expensemanager.feature.analysis.AnalysisScreen
import com.naveenapps.expensemanager.feature.category.transaction.CategoryTransactionTabScreen
import com.naveenapps.expensemanager.feature.dashboard.DashboardScreen
import com.naveenapps.expensemanager.feature.export.ExportScreen
import com.naveenapps.expensemanager.feature.settings.autobackup.AutoBackupScreen
import com.naveenapps.expensemanager.feature.settings.restore.RestoreScreen
import com.naveenapps.expensemanager.feature.transaction.create.TransactionCreateScreen
import com.naveenapps.expensemanager.feature.transaction.list.TransactionListScreen

/**
 * Android's part of the shared app shell (OpenSpec change add-shared-app-shell, D3): the screens
 * that are still Android code and Home's tabs. The reminder primer is shared (ReminderPrimerOverlay).
 */
object AndroidShell : PlatformShell {

    override fun NavGraphBuilder.platformDestinations(componentProvider: ActivityComponentProvider) {
        composable<ExpenseManagerScreens.TransactionCreate> {
            TransactionCreateScreen(shareRepository = componentProvider.getShareRepository())
        }
        composable<ExpenseManagerScreens.ExportScreen> {
            ExportScreen()
        }
        composable<ExpenseManagerScreens.AutoBackupScreen> {
            AutoBackupScreen()
        }
        composable<ExpenseManagerScreens.RestoreScreen> {
            RestoreScreen()
        }
    }

    @Composable
    override fun HomeTab(tab: HomeScreenBottomBarItems) {
        when (tab) {
            HomeScreenBottomBarItems.Home -> DashboardScreen()
            HomeScreenBottomBarItems.Analysis -> AnalysisScreen()
            HomeScreenBottomBarItems.Transaction -> TransactionListScreen(showAddButton = false)
            HomeScreenBottomBarItems.Category -> CategoryTransactionTabScreen(showAddButton = false)
        }
    }

    @Composable
    override fun HomeOverlay(viewModel: HomeViewModel) = ReminderPrimerOverlay(viewModel)

    @Composable
    override fun rememberExitApp(): () -> Unit {
        val activity = LocalActivity.current
        return remember(activity) { { activity?.finish() } }
    }
}
