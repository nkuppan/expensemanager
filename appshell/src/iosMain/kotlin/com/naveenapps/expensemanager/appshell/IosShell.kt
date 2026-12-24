package com.naveenapps.expensemanager.appshell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.feature.analysis.AnalysisScreen
import com.naveenapps.expensemanager.feature.category.transaction.CategoryTransactionTabScreen
import com.naveenapps.expensemanager.feature.dashboard.DashboardScreen
import com.naveenapps.expensemanager.feature.transaction.create.TransactionCreateRoute
import com.naveenapps.expensemanager.feature.transaction.list.TransactionListScreen

/**
 * iOS's part of the shared app shell (OpenSpec change add-shared-app-shell, D7): the shared
 * transaction form, and a "not available yet" screen for the routes and tabs that are still
 * Android code.
 */
object IosShell : PlatformShell {

    override fun NavGraphBuilder.platformDestinations(componentProvider: ActivityComponentProvider) {
        // The form itself is shared; no App Store review prompt yet (Phase 4).
        composable<ExpenseManagerScreens.TransactionCreate> { TransactionCreateRoute(onRequestReview = {}) }
        composable<ExpenseManagerScreens.ExportScreen> { NotAvailableYetScreen() }
        composable<ExpenseManagerScreens.AutoBackupScreen> { NotAvailableYetScreen() }
        composable<ExpenseManagerScreens.RestoreScreen> { NotAvailableYetScreen() }
    }

    @Composable
    override fun HomeTab(tab: HomeScreenBottomBarItems) {
        when (tab) {
            HomeScreenBottomBarItems.Home -> DashboardScreen()
            HomeScreenBottomBarItems.Transaction -> TransactionListScreen(showAddButton = false)
            HomeScreenBottomBarItems.Category -> CategoryTransactionTabScreen(showAddButton = false)
            HomeScreenBottomBarItems.Analysis -> AnalysisScreen()
        }
    }

    @Composable
    override fun HomeOverlay(viewModel: HomeViewModel) = ReminderPrimerOverlay(viewModel)

    @Composable
    override fun rememberExitApp(): () -> Unit = remember { {} }
}

/** No share sheet, store page or links on iOS yet (Phase 4): every call does nothing. */
object IosComponentProvider : ActivityComponentProvider {
    private val share = object : ShareRepository {
        override fun sendEmail(filePath: String?) = Unit
        override fun share(filePath: String?) = Unit
        override fun print(filePath: String?) = Unit
        override fun openRateUs() = Unit
        override suspend fun requestInAppReview() = Unit
        override fun openPrivacy() = Unit
        override fun openTerms() = Unit
        override fun openAboutUs() = Unit
        override fun openGithub() = Unit
        override fun openInstagram() = Unit
        override fun openTwitter() = Unit
        override fun openAppSettings() = Unit
    }

    override fun getShareRepository(): ShareRepository = share
}
