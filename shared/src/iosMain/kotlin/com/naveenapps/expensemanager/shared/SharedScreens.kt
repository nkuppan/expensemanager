package com.naveenapps.expensemanager.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.naveenapps.expensemanager.appshell.App
import com.naveenapps.expensemanager.appshell.IosComponentProvider
import com.naveenapps.expensemanager.appshell.IosShell
import com.naveenapps.expensemanager.appshell.lock.AppLockGate
import com.naveenapps.expensemanager.appshell.resources.Res as AppShellRes
import com.naveenapps.expensemanager.appshell.resources.app_lock_title
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

/** The shared Compose app for Swift (OpenSpec change add-ios-app). Call [SharedApp.start] first. */
object SharedScreens {

    /**
     * The whole shared app (OpenSpec change add-shared-app-shell, D7): Home with its bottom bar and
     * every shared screen; screens that are still Android code show "not available yet".
     */
    fun app(): UIViewController = ComposeUIViewController {
        // Rebuilt from scratch after SharedApp.restart() (a restore), with fresh view models: the
        // old ones are cleared before the graph stops (OpenSpec change add-ios-backup-and-restore).
        val generation by SharedApp.generation.collectAsState()
        if (generation >= 0) {
            key(generation) {
                val owner = remember { AppViewModelStoreOwner() }
                DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
                CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { AppContent() }
            }
        }
    }

    @Composable
    private fun AppContent() {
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
        // App lock (OpenSpec change add-ios-app-lock): the shared gate over the app, Face ID or
        // the passcode to unlock, and the app-switcher blur while the lock or the privacy setting is on.
        val settingsRepository = koinInject<SettingsRepository>()
        // Nothing is drawn until the setting is read, so a locked app never shows a frame of content.
        val appLockSetting by settingsRepository.isAppLockEnabled().collectAsState(initial = null)
        val isAppLockEnabled = appLockSetting ?: return
        val hidesInSwitcher by settingsRepository.isScreenshotBlocked().collectAsState(initial = false)
        val isAuthenticated by IosAppLock.state.isAuthenticated.collectAsState()
        LaunchedEffect(isAppLockEnabled, hidesInSwitcher) {
            IosAppLock.start()
            IosAppLock.hidesContent = isAppLockEnabled || hidesInSwitcher
        }
        val unlockReason = stringResource(AppShellRes.string.app_lock_title)
        AppLockGate(
            isLocked = isAppLockEnabled && !isAuthenticated,
            isDarkTheme = isDarkTheme,
            onUnlock = { IosAppLock.authenticate(unlockReason) },
            // iOS has no system back out of the app.
            onBack = null,
        ) {
            App(
                navigator = koinInject<AppComposeNavigator>(),
                componentProvider = IosComponentProvider,
                isDarkTheme = isDarkTheme,
                landing = ExpenseManagerScreens.Home,
                platform = IosShell,
            ) { navHostController ->
                // A tapped reminder opens the add form, as on Android (OpenSpec change
                // add-ios-notification-taps). Navigate the controller directly once it has a
                // destination, so a tap that launched the app isn't dropped (Android's MainScreen).
                val scheduler = koinInject<IosNotificationScheduler>()
                val tap by scheduler.taps.collectAsState()
                LaunchedEffect(tap) {
                    val pending = tap ?: return@LaunchedEffect
                    if (pending.opensQuickAdd) {
                        snapshotFlow { navHostController.currentBackStackEntry }.filterNotNull().first()
                        navHostController.navigate(ExpenseManagerScreens.TransactionCreate(null)) {
                            launchSingleTop = true
                        }
                    }
                    scheduler.tapHandled()
                }
            }
        }
    }
}

/** The UI's view models, cleared when the UI is rebuilt after a restore. */
private class AppViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
