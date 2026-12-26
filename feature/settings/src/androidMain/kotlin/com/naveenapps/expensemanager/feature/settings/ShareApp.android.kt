package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.naveenapps.expensemanager.core.common.utils.AppShareLink
import com.naveenapps.expensemanager.core.common.utils.shareAppMessage
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.share_app
import com.naveenapps.expensemanager.feature.settings.resources.share_app_text
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun rememberShareApp(): () -> Unit {
    val context = LocalContext.current
    val link = remember { AppShareLink.playStore(AppShareLink.MEDIUM_SETTINGS) }
    val message = stringResource(Res.string.share_app_text, link)
    val title = stringResource(Res.string.share_app)
    return remember(context, message, title) {
        { context.shareAppMessage(message = message, chooserTitle = title) }
    }
}

// AppCompat switches the language in the app (the language dialog).
@Composable
internal actual fun rememberOpenSystemLanguageSettings(): (() -> Unit)? = null

internal actual val canBlockScreenshots: Boolean = true
