package com.naveenapps.expensemanager.feature.dashboard

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.naveenapps.expensemanager.core.common.utils.AppShareLink
import com.naveenapps.expensemanager.core.common.utils.shareAppMessage
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.home_share_button
import com.naveenapps.expensemanager.feature.dashboard.resources.home_share_text
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun rememberShareApp(): () -> Boolean {
    val context = LocalContext.current
    val link = remember { AppShareLink.playStore(AppShareLink.MEDIUM_HOME_BANNER) }
    val message = stringResource(Res.string.home_share_text, link)
    val title = stringResource(Res.string.home_share_button)
    return remember(context, message, title) {
        { context.shareAppMessage(message = message, chooserTitle = title) }
    }
}

@Composable
internal actual fun rememberHomeWidget(): HomeWidget? {
    val context = LocalContext.current
    return remember(context) { AndroidHomeWidget(context.applicationContext) }
}

private class AndroidHomeWidget(private val context: Context) : HomeWidget {
    private fun providers(manager: AppWidgetManager): List<ComponentName> = manager.getInstalledProvidersForPackage(context.packageName, null).map { it.provider }

    override fun isPlaced(): Boolean = runCatching {
        val manager = AppWidgetManager.getInstance(context)
        providers(manager).any { manager.getAppWidgetIds(it).isNotEmpty() }
    }.getOrDefault(false)

    override fun requestPin() {
        runCatching {
            val manager = AppWidgetManager.getInstance(context)
            val provider = providers(manager).firstOrNull() ?: return
            manager.requestPinAppWidget(provider, null, null)
        }
    }
}
