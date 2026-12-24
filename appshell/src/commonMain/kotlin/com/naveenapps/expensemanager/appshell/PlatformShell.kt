package com.naveenapps.expensemanager.appshell

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider

/**
 * What the shared [App] asks of each platform while some screens are still platform code
 * (OpenSpec change add-shared-app-shell, D3). Android supplies its real screens; iOS supplies a
 * "not available yet" placeholder. Every route is registered exactly once: by [App] for shared
 * screens ([SHARED_ROUTES]), by [platformDestinations] for the rest ([PLATFORM_ROUTES]).
 */
interface PlatformShell {
    /** The routes whose screens are platform code ([PLATFORM_ROUTES]). */
    fun NavGraphBuilder.platformDestinations(componentProvider: ActivityComponentProvider)

    /** The content of one of Home's bottom-bar tabs. */
    @Composable
    fun HomeTab(tab: HomeScreenBottomBarItems)

    /** Drawn over Home: Android's reminder primer and notification permission; nothing on iOS. */
    @Composable
    fun HomeOverlay(viewModel: HomeViewModel)

    /** Back on the app's start tab: Android finishes the Activity; iOS does nothing. */
    @Composable
    fun rememberExitApp(): () -> Unit
}
