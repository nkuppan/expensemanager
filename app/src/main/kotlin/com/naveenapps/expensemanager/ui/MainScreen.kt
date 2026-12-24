package com.naveenapps.expensemanager.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.naveenapps.expensemanager.appshell.App
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.ActivityComponentProvider
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

@Composable
fun MainScreen(
    composeNavigator: AppComposeNavigator,
    componentProvider: ActivityComponentProvider,
    isDarkTheme: Boolean,
    landingScreen: ExpenseManagerScreens,
    pendingQuickAdd: Boolean = false,
    onQuickAddHandled: () -> Unit = {},
    pendingOpenAutoBackup: Boolean = false,
    onOpenAutoBackupHandled: () -> Unit = {},
    pendingSharedReceipt: Boolean = false,
    onSharedReceiptHandled: () -> Unit = {},
) {
    App(
        navigator = composeNavigator,
        componentProvider = componentProvider,
        isDarkTheme = isDarkTheme,
        landing = landingScreen,
        platform = AndroidShell,
    ) { navHostController ->
        // Quick add (widget "+", launcher shortcut, reminder tap): open the keypad on top of
        // Home. Navigate the controller directly rather than via composeNavigator, whose
        // command stream drops anything sent before its collector subscribes (cold start).
        LaunchedEffect(pendingQuickAdd) {
            if (!pendingQuickAdd) return@LaunchedEffect
            // Wait until the NavHost has its graph and a start destination.
            snapshotFlow { navHostController.currentBackStackEntry }.filterNotNull().first()
            navHostController.navigate(ExpenseManagerScreens.TransactionCreate(null)) {
                launchSingleTop = true
            }
            onQuickAddHandled()
        }

        // Receipt shared from another app: open the add screen pre-filled. No launchSingleTop,
        // so an add screen that's already open doesn't swallow the new receipt.
        LaunchedEffect(pendingSharedReceipt) {
            if (!pendingSharedReceipt) return@LaunchedEffect
            snapshotFlow { navHostController.currentBackStackEntry }.filterNotNull().first()
            navHostController.navigate(ExpenseManagerScreens.TransactionCreate(id = null, fromShare = true))
            onSharedReceiptHandled()
        }

        // "Automatic backup failed" notification: same direct navigation as quick add.
        LaunchedEffect(pendingOpenAutoBackup) {
            if (!pendingOpenAutoBackup) return@LaunchedEffect
            snapshotFlow { navHostController.currentBackStackEntry }.filterNotNull().first()
            navHostController.navigate(ExpenseManagerScreens.AutoBackupScreen) {
                launchSingleTop = true
            }
            onOpenAutoBackupHandled()
        }
    }
}
