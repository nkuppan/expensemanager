package com.naveenapps.expensemanager.core.settings.display

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.systemTimeZone
import platform.Foundation.timeZoneWithName

/**
 * NSDateFormatter with the same pattern (OpenSpec change make-date-time-display-text-multiplatform,
 * design D3). [WESTERN_DIGITS] maps to en_US_POSIX (fixed, ignores the user's overrides); null is
 * the current locale. NSDateFormatter isn't safe to share between threads, so every call uses its
 * own, as NSLocaleNumberFormats does.
 */
internal actual fun formatDateTime(epochMillis: Long, pattern: String, localeTag: String?, timeZoneId: String?): String {
    val formatter = NSDateFormatter()
    formatter.locale = when (localeTag) {
        null -> NSLocale.currentLocale
        WESTERN_DIGITS -> NSLocale(localeIdentifier = "en_US_POSIX")
        else -> NSLocale(localeIdentifier = localeTag.replace('-', '_'))
    }
    formatter.timeZone = timeZoneId?.let { NSTimeZone.timeZoneWithName(it) } ?: NSTimeZone.systemTimeZone
    formatter.dateFormat = pattern
    return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0))
}

/** The locale's preferred hour format: "j" resolves to "H…" (24-hour) or "h… a" (12-hour). */
internal actual fun systemUses24HourClock(): Boolean {
    val skeleton = NSDateFormatter.dateFormatFromTemplate("j", 0u, NSLocale.currentLocale) ?: return true
    return !skeleton.contains('a')
}
