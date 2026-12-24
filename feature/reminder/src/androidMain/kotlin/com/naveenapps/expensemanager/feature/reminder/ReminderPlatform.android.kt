package com.naveenapps.expensemanager.feature.reminder

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberReminderPlatform(): ReminderPlatform {
    val context = LocalContext.current
    return remember(context) { AndroidReminderPlatform(context) }
}

private class AndroidReminderPlatform(private val context: Context) : ReminderPlatform {

    override val phoneBrand: PhoneBrand? = PhoneBrand.fromManufacturer(Build.MANUFACTURER)

    override fun relativeTime(at: Long): String = DateUtils.getRelativeDateTimeString(
        context,
        at,
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.WEEK_IN_MILLIS,
        0,
    ).toString()

    override fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        startSafely(intent) { appDetails() }
    }

    // The list of apps under battery optimisation: no special permission (unlike asking directly,
    // which Play restricts), and the user picks Expense Manager there.
    override fun openBatterySettings() {
        startSafely(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) { appDetails() }
    }

    override fun openUrl(url: String) {
        startSafely(Intent(Intent.ACTION_VIEW, Uri.parse(url))) { null }
    }

    private fun appDetails() = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", context.packageName, null))

    private fun startSafely(intent: Intent, fallback: () -> Intent?) {
        try {
            context.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            fallback()?.let { runCatching { context.startActivity(it) } }
        }
    }
}
