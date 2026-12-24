package com.naveenapps.expensemanager.core.designsystem.ui.permission

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
actual fun rememberNotificationPermission(): NotificationPermissionState {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        // No runtime permission before Android 13.
        return remember(context) { AlwaysGranted(context) }
    }
    val callback = remember { CallbackHolder() }
    val permission = rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) { granted ->
        callback.pending?.invoke(granted)
        callback.pending = null
    }
    return remember(permission, context) { AndroidNotificationPermission(permission, callback, context) }
}

private class CallbackHolder {
    var pending: ((Boolean) -> Unit)? by mutableStateOf(null)
}

@OptIn(ExperimentalPermissionsApi::class)
private class AndroidNotificationPermission(
    private val permission: PermissionState,
    private val callback: CallbackHolder,
    private val context: Context,
) : NotificationPermissionState {
    override val isGranted: Boolean get() = permission.status.isGranted
    override val isReady: Boolean = true
    override val shouldShowRationale: Boolean get() = permission.status.shouldShowRationale

    override fun request(onResult: (Boolean) -> Unit) {
        callback.pending = onResult
        permission.launchPermissionRequest()
    }

    override fun canShowSystemDialog(asksSoFar: Int): Boolean = asksSoFar == 0 || permission.status.shouldShowRationale

    override fun openSettings() = openAppNotificationSettings(context)
}

private class AlwaysGranted(private val context: Context) : NotificationPermissionState {
    override val isGranted = true
    override val isReady = true
    override val shouldShowRationale = false
    override fun request(onResult: (Boolean) -> Unit) = onResult(true)
    override fun canShowSystemDialog(asksSoFar: Int) = false
    override fun openSettings() = openAppNotificationSettings(context)
}

private fun openAppNotificationSettings(context: Context) {
    val notificationSettings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(notificationSettings)
    } catch (error: ActivityNotFoundException) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.fromParts("package", context.packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
