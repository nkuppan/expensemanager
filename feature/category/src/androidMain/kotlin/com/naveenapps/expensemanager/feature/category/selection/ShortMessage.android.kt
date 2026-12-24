package com.naveenapps.expensemanager.feature.category.selection

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun rememberShortMessage(): (String) -> Unit {
    val activity = LocalActivity.current
    return remember(activity) {
        { message ->
            if (activity != null && !activity.isFinishing) {
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
