package com.naveenapps.expensemanager.core.designsystem.ui.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/**
 * Whether the app may show notifications, and asking for it (OpenSpec change
 * add-ios-notifications, D6). Shared screens use this instead of Android's permission APIs:
 * Android's POST_NOTIFICATIONS (always granted below Android 13), iOS's UNUserNotificationCenter
 * authorisation. The status is read again when the screen comes back (from Settings, say).
 */
@Stable
interface NotificationPermissionState {
    val isGranted: Boolean

    /** False until the status has been read (iOS reads it asynchronously; Android at once). */
    val isReady: Boolean

    /** Android: the system wants an explanation before asking again. iOS: never. */
    val shouldShowRationale: Boolean

    /**
     * Shows the system dialog when it can still appear and calls [onResult] with the answer; when
     * it can't (iOS after the first answer), [onResult] gets the current status at once.
     */
    fun request(onResult: (Boolean) -> Unit = {})

    /**
     * Whether [request] would still show the system dialog, given how often the app has asked so
     * far ([asksSoFar], kept by FeedbackRepository). Android: never asked yet, or it wants a
     * rationale (one denial); after a second denial it shows nothing. iOS: not answered yet. When
     * false, send the user to [openSettings] instead.
     */
    fun canShowSystemDialog(asksSoFar: Int): Boolean

    /** The app's notification settings page in the system Settings. */
    fun openSettings()
}

@Composable
expect fun rememberNotificationPermission(): NotificationPermissionState
