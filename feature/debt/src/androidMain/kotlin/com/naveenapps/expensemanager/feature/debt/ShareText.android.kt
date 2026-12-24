package com.naveenapps.expensemanager.feature.debt

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberShareText(): (title: String, text: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { title, text ->
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text)
            runCatching { context.startActivity(Intent.createChooser(send, title)) }
        }
    }
}
