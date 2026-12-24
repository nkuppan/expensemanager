package com.naveenapps.expensemanager.feature.onboarding.flow

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberCanAddWidget(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val manager = AppWidgetManager.getInstance(context)
            val providers: List<ComponentName> = manager.getInstalledProvidersForPackage(context.packageName, null).map { it.provider }
            manager.isRequestPinAppWidgetSupported &&
                providers.isNotEmpty() &&
                providers.all { manager.getAppWidgetIds(it).isEmpty() }
        }.getOrDefault(false)
    }
}
