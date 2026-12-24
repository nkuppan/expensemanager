package com.naveenapps.expensemanager.feature.debt

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun rememberContactPicker(
    onPicked: (String) -> Unit,
    onNamePicked: (String) -> Unit,
    onUnavailable: () -> Unit,
): (() -> Unit)? {
    // The system contact picker: no contacts permission, the app only sees the one contact.
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        uri?.let { onPicked(it.toString()) }
    }
    return remember(launcher) {
        {
            try {
                launcher.launch(null)
            } catch (_: ActivityNotFoundException) {
                onUnavailable()
            }
        }
    }
}
