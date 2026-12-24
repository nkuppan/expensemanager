package com.naveenapps.expensemanager.core.designsystem.ui.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatus
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberNotificationPermission(): NotificationPermissionState {
    val permission = remember { IosNotificationPermission() }
    // Back from Settings, or the first time the screen shows.
    LifecycleResumeEffect(permission) {
        permission.refresh()
        onPauseOrDispose { }
    }
    return permission
}

/**
 * UNUserNotificationCenter's authorisation. iOS shows its dialog once (while the status is "not
 * determined"); after that only Settings can change it, so [request] then answers at once.
 */
private class IosNotificationPermission : NotificationPermissionState {
    /** A test binary has no app bundle, and UNUserNotificationCenter throws without one. */
    private val available = NSBundle.mainBundle.bundleIdentifier != null

    private var status: UNAuthorizationStatus? by mutableStateOf(null)

    override val isGranted: Boolean
        get() = status == UNAuthorizationStatusAuthorized ||
            status == UNAuthorizationStatusProvisional ||
            status == UNAuthorizationStatusEphemeral

    override val isReady: Boolean get() = !available || status != null

    override val shouldShowRationale: Boolean = false

    fun refresh() {
        if (!available) return
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            val current = settings?.authorizationStatus
            dispatch_async(dispatch_get_main_queue()) { status = current }
        }
    }

    override fun request(onResult: (Boolean) -> Unit) {
        if (!available) return onResult(false)
        if (status != null && status != UNAuthorizationStatusNotDetermined) return onResult(isGranted)
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
        ) { granted, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                refresh()
                onResult(granted)
            }
        }
    }

    override fun canShowSystemDialog(asksSoFar: Int): Boolean = available && (status == null || status == UNAuthorizationStatusNotDetermined)

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenNotificationSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
    }
}
