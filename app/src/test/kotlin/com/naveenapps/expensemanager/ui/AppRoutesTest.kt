package com.naveenapps.expensemanager.ui

import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.createGraph
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.appshell.PLATFORM_ROUTES
import com.naveenapps.expensemanager.appshell.SHARED_ROUTES
import com.naveenapps.expensemanager.appshell.appDestinations
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Every route of ExpenseManagerScreens has exactly one destination in the app's graph: the shared
 * shell's plus Android's (OpenSpec change add-shared-app-shell, D3).
 */
@RunWith(RobolectricTestRunner::class)
class AppRoutesTest {

    private val componentProvider = object : ActivityComponentProvider {
        override fun getShareRepository() = error("not called while building the graph")
    }

    /** Every route in ExpenseManagerScreens (kotlin-reflect isn't on the classpath, so listed here). */
    private val allRoutes = listOf(
        "Onboarding",
        "Home",
        "AccountList",
        "CategoryList",
        "BudgetList",
        "TransactionList",
        "Settings",
        "CategoryTransaction",
        "AnalysisScreen",
        "ExportScreen",
        "ReminderScreen",
        "CurrencyCustomiseScreen",
        "AboutUsScreen",
        "OpenSourceLicenses",
        "OpenSourceLicenseDetail",
        "AdvancedSettingsScreen",
        "AccountReOrderScreen",
        "NotificationCentre",
        "DashboardReOrder",
        "RecurringTransactions",
        "AutoBackupScreen",
        "RestoreScreen",
        "AccountCreate",
        "CategoryCreate",
        "CategoryDetails",
        "BudgetCreate",
        "BudgetDetails",
        "TransactionCreate",
        "RecurringTransactionEdit",
        "TagList",
        "DebtList",
        "DebtPerson",
        "DebtEntry",
    )

    private fun destinationNames(): List<String> {
        val navController = NavHostController(ApplicationProvider.getApplicationContext()).apply {
            navigatorProvider.addNavigator(ComposeNavigator())
        }
        val graph = navController.createGraph(startDestination = ExpenseManagerScreens.Home) {
            appDestinations(componentProvider, AndroidShell)
        }
        return graph.map { destination ->
            destination.route.orEmpty().substringBefore('?').substringBefore('/').substringAfterLast('.')
        }
    }

    @Test
    fun sharedAndPlatformListsAreDisjointAndCoverEveryRoute() {
        val all = SHARED_ROUTES + PLATFORM_ROUTES
        assertThat(all).containsNoDuplicates()
        assertThat(all.map { it.simpleName }).containsExactlyElementsIn(allRoutes)
    }

    @Test
    fun everyRouteHasOneDestination() {
        val names = destinationNames()
        assertThat(names).containsNoDuplicates()
        assertThat(names).containsExactlyElementsIn((SHARED_ROUTES + PLATFORM_ROUTES).map { it.simpleName })
    }
}
