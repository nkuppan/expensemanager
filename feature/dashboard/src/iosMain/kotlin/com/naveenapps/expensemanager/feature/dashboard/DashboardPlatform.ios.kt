package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.ui.utils.presentShareSheet
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.home_share_text
import org.jetbrains.compose.resources.stringResource

// No home-screen widget on iOS yet (WidgetKit later, if decided). Sharing uses the system share sheet.

@Composable
internal actual fun rememberHomeWidget(): HomeWidget? = null

/**
 * The app's website, which links both stores: an iOS app may not point to Google Play (App Review).
 * Switch to "https://apps.apple.com/app/id<APP_STORE_ID>" once the App Store listing exists.
 */
private const val STORE_LINK = "https://expensemanager.naveenapps.com"

@Composable
internal actual fun rememberShareApp(): () -> Boolean {
    val message = stringResource(Res.string.home_share_text, STORE_LINK)
    return remember(message) {
        {
            presentShareSheet(listOf(message))
            true
        }
    }
}
