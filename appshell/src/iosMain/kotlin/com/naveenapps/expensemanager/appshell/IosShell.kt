package com.naveenapps.expensemanager.appshell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

/**
 * iOS's part of the shared app shell (OpenSpec change add-shared-app-shell, D7): the shared
 * transaction form, and a "not available yet" screen for the routes and tabs that are still
 * Android code.
 */
object IosShell : PlatformShell {

    override fun NavGraphBuilder.platformDestinations(componentProvider: ActivityComponentProvider) {
        // The form itself is shared; the review prompt is the App Store's (add-ios-share-and-links).
        composable<ExpenseManagerScreens.TransactionCreate> {
            val scope = rememberCoroutineScope()
            TransactionCreateRoute(
                onRequestReview = { scope.launch { componentProvider.getShareRepository().requestInAppReview() } },
            )
        }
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

/** iOS's share sheet, links and review prompt (`IosShareRepository`, change add-ios-share-and-links). */
object IosComponentProvider : ActivityComponentProvider {
    override fun getShareRepository(): ShareRepository = KoinPlatform.getKoin().get()
}
