package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.core.designsystem.ui.utils.presentShareSheet
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.share_app_text
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

/**
 * The app's website, which links both stores: an iOS app may not point to Google Play (App Review).
 * Switch to "https://apps.apple.com/app/id<APP_STORE_ID>" once the App Store listing exists.
 */
private const val STORE_LINK = "https://expensemanager.naveenapps.com"

@Composable
internal actual fun rememberShareApp(): () -> Unit {
    val message = stringResource(Res.string.share_app_text, STORE_LINK)
    return remember(message) {
        {
            presentShareSheet(listOf(message))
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
