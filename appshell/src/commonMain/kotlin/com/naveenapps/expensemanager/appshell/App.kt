package com.naveenapps.expensemanager.appshell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.navigation.handleNavigationCommands
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import org.koin.compose.koinInject

/**
 * The whole app below the platform host: theme, the one NavHost, the navigator's commands and
 * screen-view analytics. [onNavController] lets the host navigate directly (Android's quick add,
 * shared receipt and auto-backup notification).
 */
@Composable
fun App(
    navigator: AppComposeNavigator,
    componentProvider: ActivityComponentProvider,
    isDarkTheme: Boolean,
    landing: ExpenseManagerScreens,
    platform: PlatformShell,
    onNavController: @Composable (NavHostController) -> Unit = {},
) {
    ExpenseManagerTheme(isDarkTheme = isDarkTheme) {
        val navHostController = rememberNavController()
        val analyticsRepository: AnalyticsRepository = koinInject()

        // One screen_view per navigation destination. Type-safe routes look like
        // "com.naveenapps...ExpenseManagerScreens.TransactionCreate?id={id}", so keep only
        // the class name ("TransactionCreate") to get stable, readable screen names.
        DisposableEffect(navHostController) {
            val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
                val screenName = destination.route
                    ?.substringBefore('?')
                    ?.substringBefore('/')
                    ?.substringAfterLast('.')
                    ?: return@OnDestinationChangedListener
                analyticsRepository.setCurrentScreen(screenName)
            }
            navHostController.addOnDestinationChangedListener(listener)
            onDispose { navHostController.removeOnDestinationChangedListener(listener) }
        }

        LaunchedEffect(Unit) {
            navigator.handleNavigationCommands(navHostController)
        }

        onNavController(navHostController)

        NavHost(
            navController = navHostController,
            startDestination = landing,
        ) {
            appDestinations(componentProvider, platform)
        }
    }
}
