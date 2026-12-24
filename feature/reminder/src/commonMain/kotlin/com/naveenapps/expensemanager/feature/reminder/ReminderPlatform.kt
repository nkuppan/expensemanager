package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.runtime.Composable

/** What the delivery section needs from the phone: time text and the system settings pages. */
internal interface ReminderPlatform {
    /** The phone maker's brand when its battery saver needs extra steps, else null. */
    val phoneBrand: PhoneBrand?

    /** [at] (epoch millis) as text relative to now, e.g. "Yesterday, 9:00 PM". */
    fun relativeTime(at: Long): String

    fun openNotificationSettings()

    fun openBatterySettings()

    fun openUrl(url: String)
}

@Composable
internal expect fun rememberReminderPlatform(): ReminderPlatform
