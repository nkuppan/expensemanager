package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Home's pieces that need the platform (OpenSpec change move-dashboard-screen-to-common): widget
// pinning and the share sheet. The notification permission is core:designsystem's
// rememberNotificationPermission (OpenSpec change add-ios-notifications).

/** The app's home-screen widget: whether one is placed, and asking the launcher to pin one. */
internal interface HomeWidget {
    fun isPlaced(): Boolean

    fun requestPin()
}

/** Android's widget; null where the app has none yet (iOS). */
@Composable
internal expect fun rememberHomeWidget(): HomeWidget?

/** Shares the app's pitch and store link; the returned call is true when the share sheet opened. */
@Composable
internal expect fun rememberShareApp(): () -> Boolean
