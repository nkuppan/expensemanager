package com.naveenapps.expensemanager.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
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
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.settings.display.DateTimeDisplaySettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

/** The shared Compose app for Swift (OpenSpec change add-ios-app). Call [SharedApp.start] first. */
object SharedScreens {

    /**
     * The whole shared app (OpenSpec change add-shared-app-shell, D7): Home with its bottom bar and
     * every shared screen. [onReady] runs once the first screen is drawn: the app's splash (Swift,
     * the launch screen's look) stays over it until then, as Android's splash screen waits
     * (OpenSpec change add-ios-splash).
     */
    fun app(onReady: () -> Unit): UIViewController = ComposeUIViewController {
        // Rebuilt from scratch after SharedApp.restart() (a restore), with fresh view models: the
        // old ones are cleared before the graph stops (OpenSpec change add-ios-backup-and-restore).
        val generation by SharedApp.generation.collectAsState()
        if (generation >= 0) {
            key(generation) {
                val owner = remember { AppViewModelStoreOwner() }
                DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
                CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { AppContent(onReady) }
            }
        }
    }

    @Composable
    private fun AppContent(onReady: () -> Unit) {
        StartupTrace.mark("first_composition")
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
        // First run (OpenSpec change add-ios-onboarding): onboarding until it is finished, then Home,
        // as Android's MainActivity. Read once per launch; nothing is drawn until it is known.
        val getOnboardingStatus = koinInject<GetOnboardingStatusUseCase>()
        val onboardingStatus by produceState<Boolean?>(initialValue = null, getOnboardingStatus) {
            // Android's splash also waits for the date and time formats (DateTimeDisplaySettings).
            withTimeoutOrNull(SETTINGS_WAIT_MILLIS) { while (!DateTimeDisplaySettings.isLoaded) delay(10) }
            StartupTrace.mark(if (DateTimeDisplaySettings.isLoaded) "date_settings_loaded" else "date_settings_timed_out")
            value = runCatching { getOnboardingStatus() }.getOrDefault(true)
            StartupTrace.mark("onboarding_status_read")
        }
        val onboardingDone = onboardingStatus ?: return

        // App lock (OpenSpec change add-ios-app-lock): the shared gate over the app, Face ID or
        // the passcode to unlock, and the app-switcher blur while the lock or the privacy setting is on.
        val settingsRepository = koinInject<SettingsRepository>()
        // Nothing is drawn until the setting is read, so a locked app never shows a frame of content.
        val appLockSetting by settingsRepository.isAppLockEnabled().collectAsState(initial = null)
        val isAppLockEnabled = appLockSetting ?: return
        val hidesInSwitcher by settingsRepository.isScreenshotBlocked().collectAsState(initial = false)
        val isAuthenticated by IosAppLock.state.isAuthenticated.collectAsState()
        LaunchedEffect(Unit) {
            // A few frames first, so the screen under the splash has drawn its content (Home waits
            // a moment for its "Open the app on" setting) and the splash doesn't fade into a
            // blank frame.
            repeat(SPLASH_SETTLE_FRAMES) { withFrameNanos { } }
            StartupTrace.mark("splash_hidden")
            onReady()
        }
        LaunchedEffect(isAppLockEnabled, hidesInSwitcher) {
            IosAppLock.start()
            IosAppLock.hidesContent = isAppLockEnabled || hidesInSwitcher
        }
        val unlockReason = stringResource(AppShellRes.string.app_lock_title)
        AppLockGate(
            // As Android: no lock during onboarding.
            isLocked = onboardingDone && isAppLockEnabled && !isAuthenticated,
            isDarkTheme = isDarkTheme,
            onUnlock = { IosAppLock.authenticate(unlockReason) },
            // iOS has no system back out of the app.
            onBack = null,
        ) {
            App(
                navigator = koinInject<AppComposeNavigator>(),
                componentProvider = IosComponentProvider,
                isDarkTheme = isDarkTheme,
                landing = if (onboardingDone) ExpenseManagerScreens.Home else ExpenseManagerScreens.Onboarding,
                platform = IosShell,
            ) { navHostController ->
                // A tapped reminder opens the add form, as on Android (OpenSpec change
                // add-ios-notification-taps). Navigate the controller directly once it has a
                // destination, so a tap that launched the app isn't dropped (Android's MainScreen).
                val scheduler = koinInject<IosNotificationScheduler>()
                val tap by scheduler.taps.collectAsState()
                LaunchedEffect(tap) {
                    val pending = tap ?: return@LaunchedEffect
                    // Before onboarding there's nowhere sensible to add (as Android).
                    if (pending.opensQuickAdd && onboardingDone) {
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

/** Frames drawn under the splash before it fades (about 50 ms at 60 Hz). */
private const val SPLASH_SETTLE_FRAMES = 3

/** At most this long behind the splash for the date and time settings (normally a few ms); then the defaults. */
private const val SETTINGS_WAIT_MILLIS = 500L

/** The UI's view models, cleared when the UI is rebuilt after a restore. */
private class AppViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
