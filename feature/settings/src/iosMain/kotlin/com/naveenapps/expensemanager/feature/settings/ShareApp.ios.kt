package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.share_app_text
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

/** Until the iOS app has an App Store page, the pitch carries the store's web link. */
private const val STORE_LINK = "https://play.google.com/store/apps/details?id=com.naveenapps.expensemanager"

@Composable
internal actual fun rememberShareApp(): () -> Unit {
    val message = stringResource(Res.string.share_app_text, STORE_LINK)
    return remember(message) {
        {
            val controller = UIActivityViewController(activityItems = listOf(message), applicationActivities = null)
            UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(controller, true, null)
        }
    }
}

/** The app's page in the Settings app, where iOS lists its languages (per-app language). */
@Composable
internal actual fun rememberOpenSystemLanguageSettings(): (() -> Unit)? = remember {
    {
        NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let { url ->
            UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
        }
    }
}

internal actual val canBlockScreenshots: Boolean = false
