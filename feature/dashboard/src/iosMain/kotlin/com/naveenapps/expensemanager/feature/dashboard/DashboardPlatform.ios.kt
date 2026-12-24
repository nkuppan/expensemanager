package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.home_share_text
import org.jetbrains.compose.resources.stringResource
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

// No home-screen widget on iOS yet (WidgetKit later, if decided). Sharing uses the system share sheet.

@Composable
internal actual fun rememberHomeWidget(): HomeWidget? = null

/** Until the iOS app has an App Store page, the pitch carries the store's web link. */
private const val STORE_LINK = "https://play.google.com/store/apps/details?id=com.naveenapps.expensemanager"

@Composable
internal actual fun rememberShareApp(): () -> Boolean {
    val message = stringResource(Res.string.home_share_text, STORE_LINK)
    return remember(message) {
        {
            val controller = UIActivityViewController(activityItems = listOf(message), applicationActivities = null)
            UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(controller, true, null)
            true
        }
    }
}
