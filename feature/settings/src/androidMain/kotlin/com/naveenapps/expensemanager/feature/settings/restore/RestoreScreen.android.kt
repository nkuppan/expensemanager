package com.naveenapps.expensemanager.feature.settings.restore

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberBackupFilePicker(onPicked: (location: String?) -> Unit): () -> Boolean {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        onPicked(uri?.toString())
    }
    return remember(launcher) {
        {
            try {
                // .aes files have no registered MIME type, so filtering would hide them.
                launcher.launch(arrayOf("*/*"))
                true
            } catch (e: ActivityNotFoundException) {
                false
            }
        }
    }
}

@Composable
internal actual fun rememberRestartApp(): () -> Unit {
    val context = LocalContext.current
    return remember(context) { { context.restartApp() } }
}

/** Cold restart so the staged restore is swapped in before the database is opened. */
private fun Context.restartApp() {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
    startActivity(Intent.makeRestartActivityTask(launchIntent.component))
    Runtime.getRuntime().exit(0)
}
