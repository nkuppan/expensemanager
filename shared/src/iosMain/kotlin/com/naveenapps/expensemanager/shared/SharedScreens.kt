package com.naveenapps.expensemanager.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import com.naveenapps.expensemanager.appshell.App
import com.naveenapps.expensemanager.appshell.IosComponentProvider
import com.naveenapps.expensemanager.appshell.IosShell
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.navigation.NavigationCommand
import com.naveenapps.expensemanager.feature.transaction.create.TransactionCreateRoute
import org.koin.compose.koinInject
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

/**
 * Shared Compose screens for Swift (OpenSpec change make-transaction-form-multiplatform, design
 * D8). Call [SharedApp.start] first.
 */
object SharedScreens {

    /**
     * The shared New transaction form. [onClose] runs when the form goes back (saved, deleted,
     * discarded or closed); the caller dismisses the controller. Other navigation (create an
     * account or category) isn't available in the smoke app.
     */
    fun transactionForm(onClose: () -> Unit): UIViewController = ComposeUIViewController(
        // The smoke app's generated Info.plist has no CADisableMinimumFrameDurationOnPhone; the real
        // iOS app sets it (120 Hz) and drops this.
        configure = { enforceStrictPlistSanityCheck = false },
    ) {
        val navigator = koinInject<AppComposeNavigator>()
        LaunchedEffect(navigator) {
            navigator.navigationCommands.collect { command ->
                when (command) {
                    NavigationCommand.NavigateUp,
                    NavigationCommand.PopBackStack,
                    -> onClose()

                    else -> Unit
                }
            }
        }
        ExpenseManagerTheme {
            // No App Store review prompt yet (Phase 4).
            TransactionCreateRoute(onRequestReview = {})
        }
    }

    /**
     * The whole shared app (OpenSpec change add-shared-app-shell, D7): Home with its bottom bar and
     * every shared screen; screens that are still Android code show "not available yet".
     */
    fun app(): UIViewController = ComposeUIViewController(
        configure = { enforceStrictPlistSanityCheck = false },
    ) {
        // The saved theme (Settings → Theme), as Android's MainActivity applies it (OpenSpec change
        // add-ios-theme-and-language). The window's style keeps the status bar readable.
        val theme by koinInject<GetCurrentThemeUseCase>().invoke().collectAsState(initial = Theme(ThemeMode.SYSTEM))
        val systemDark = isSystemInDarkTheme()
        val isDarkTheme = when (theme.mode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            else -> systemDark
        }
        LaunchedEffect(theme.mode) {
            UIApplication.sharedApplication.keyWindow?.overrideUserInterfaceStyle = when (theme.mode) {
                ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
                ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
                else -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            }
        }
        App(
            navigator = koinInject<AppComposeNavigator>(),
            componentProvider = IosComponentProvider,
            isDarkTheme = isDarkTheme,
            landing = ExpenseManagerScreens.Home,
            platform = IosShell,
        )
    }
}
