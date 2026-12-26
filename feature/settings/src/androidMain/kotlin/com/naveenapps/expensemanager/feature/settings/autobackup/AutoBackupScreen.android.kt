package com.naveenapps.expensemanager.feature.settings.autobackup

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.Scope
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.share_backup
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun rememberBackupFolderPicker(onPicked: (treeUri: String?) -> Unit): (() -> Boolean)? {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        onPicked(uri?.toString())
    }
    return remember(launcher) {
        {
            try {
                launcher.launch(null)
                true
            } catch (e: ActivityNotFoundException) {
                false
            }
        }
    }
}

@Composable
internal actual fun rememberShareBackup(): (uri: String) -> Unit {
    val context = LocalContext.current
    val title = stringResource(Res.string.share_backup)
    return remember(context, title) { { uri -> context.shareBackup(Uri.parse(uri), title) } }
}

@Composable
internal actual fun rememberDriveTokenRequest(onAction: (AutoBackupAction) -> Unit): () -> Unit {
    val context = LocalContext.current

    // Google's answer to the Drive access dialog (shown only the first time).
    val driveAuthLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val token = try {
            Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data).accessToken
        } catch (e: Exception) {
            Log.w(DRIVE_LOG_TAG, "Drive authorization result failed: ${e.javaClass.simpleName}: ${e.message}")
            null
        }
        onAction(AutoBackupAction.DriveTokenReceived(token))
    }

    // authorize() answers on a later main-thread message. By then this composition may be gone (the
    // user left the page, the Activity was recreated) and its launcher unregistered, so the callbacks
    // read the latest launcher and ViewModel, and a launch that finds none registered is dropped.
    val currentDriveAuthLauncher by rememberUpdatedState(driveAuthLauncher)
    val currentOnAction by rememberUpdatedState(onAction)

    return remember(context) {
        {
            // Without Google Play services (some Huawei and de-Googled phones) there is no Drive: answer
            // "no token" at once, so a silent reconnect on opening the page ends quietly instead of
            // calling an API that isn't there.
            if (!context.isGoogleDriveAvailable()) {
                currentOnAction(AutoBackupAction.DriveTokenReceived(null))
            } else {
                val request = AuthorizationRequest.builder()
                    .setRequestedScopes(listOf(Scope(CloudBackupRepository.DRIVE_APP_DATA_SCOPE)))
                    .build()
                Identity.getAuthorizationClient(context).authorize(request)
                    .addOnSuccessListener { result ->
                        val pending = result.pendingIntent
                        if (result.hasResolution() && pending != null) {
                            try {
                                currentDriveAuthLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
                            } catch (e: IllegalStateException) {
                                // The launcher was unregistered: the page is already gone, nothing to resume.
                                Log.w(DRIVE_LOG_TAG, "Drive authorization dialog skipped: ${e.message}")
                                currentOnAction(AutoBackupAction.DriveTokenReceived(null))
                            }
                        } else {
                            currentOnAction(AutoBackupAction.DriveTokenReceived(result.accessToken))
                        }
                    }
                    .addOnFailureListener {
                        // Status 10 = DEVELOPER_ERROR: the OAuth client / SHA-1 / package name doesn't match this build.
                        Log.w(DRIVE_LOG_TAG, "Drive authorize() failed: ${it.javaClass.simpleName}: ${it.message}")
                        currentOnAction(AutoBackupAction.DriveTokenReceived(null))
                    }
            }
        }
    }
}

@Composable
internal actual fun DriveDialogsSlot(state: AutoBackupState, formatTime: (Long) -> String, onAction: (AutoBackupAction) -> Unit) {
    DriveDialogs(dialog = state.drive.dialog, formatTime = formatTime, onAction = onAction)
}

@Composable
internal actual fun DriveSectionSlot(
    state: AutoBackupState,
    localAutoEnabled: Boolean,
    formatTime: (Long) -> String,
    onAction: (AutoBackupAction) -> Unit,
) {
    val isDriveAvailable = LocalContext.current.isGoogleDriveAvailable()
    if (isDriveAvailable) {
        DriveBackupSection(
            state = state.drive,
            localAutoEnabled = localAutoEnabled,
            formatTime = formatTime,
            onAction = onAction,
        )
    }
}

private fun Context.isGoogleDriveAvailable(): Boolean = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS

private fun Context.shareBackup(uri: Uri, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = BACKUP_MIME_TYPE
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        startActivity(Intent.createChooser(send, title))
    } catch (_: ActivityNotFoundException) {
        // Nothing can receive a file; ignore.
    }
}

private const val DRIVE_LOG_TAG = "DriveBackup"

private const val BACKUP_MIME_TYPE = "application/octet-stream"
