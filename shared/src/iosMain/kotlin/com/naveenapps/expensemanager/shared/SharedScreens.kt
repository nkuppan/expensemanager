package com.naveenapps.expensemanager.shared

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ComposeUIViewController
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.NavigationCommand
import com.naveenapps.expensemanager.feature.transaction.create.TransactionCreateRoute
import org.koin.compose.koinInject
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
}
