package com.naveenapps.expensemanager.analytics

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationManagerCompat
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesPlatform
import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesTracker
import com.naveenapps.expensemanager.widget.ExpenseWidget

/** Android's answers for the shared UserPropertiesTracker (OpenSpec change add-ios-user-properties). */
class AndroidUserPropertiesPlatform(private val context: Context) : UserPropertiesPlatform {

    override suspend fun notificationsAllowed(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    override suspend fun widgetPlaced(): Boolean? = runCatching {
        GlanceAppWidgetManager(context).getGlanceIds(ExpenseWidget::class.java).isNotEmpty()
    }.getOrNull()

    // The language chosen in the app, or "system" when it follows the phone.
    override fun appLanguage(): String = AppCompatDelegate.getApplicationLocales()
        .get(0)?.language?.takeIf { it.isNotBlank() } ?: UserPropertiesTracker.LANGUAGE_SYSTEM
}
