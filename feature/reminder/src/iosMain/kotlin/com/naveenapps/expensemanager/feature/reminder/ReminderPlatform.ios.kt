package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.runtime.Composable
import platform.Foundation.NSDate
import platform.Foundation.NSRelativeDateTimeFormatter
import platform.Foundation.NSURL
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

@Composable
internal actual fun rememberReminderPlatform(): ReminderPlatform = IosReminderPlatform

// No phone-maker battery savers on iOS; notification settings are the app's page in Settings.
private object IosReminderPlatform : ReminderPlatform {

    override val phoneBrand: PhoneBrand? = null

    override fun relativeTime(at: Long): String = NSRelativeDateTimeFormatter().localizedStringForDate(
        NSDate.dateWithTimeIntervalSince1970(at / 1000.0),
        relativeToDate = NSDate(),
    )

    override fun openNotificationSettings() = open(UIApplicationOpenSettingsURLString)

    override fun openBatterySettings() = open(UIApplicationOpenSettingsURLString)

    override fun openUrl(url: String) = open(url)

    private fun open(url: String) {
        val target = NSURL.URLWithString(url) ?: return
        UIApplication.sharedApplication.openURL(target, emptyMap<Any?, Any>(), null)
    }
}
