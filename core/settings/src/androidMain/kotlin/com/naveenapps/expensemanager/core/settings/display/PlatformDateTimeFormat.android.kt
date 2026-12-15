package com.naveenapps.expensemanager.core.settings.display

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

// What core:common's DateTimeDisplay.kt did before it moved here (OpenSpec change
// make-date-time-display-text-multiplatform, design D2): one SimpleDateFormat per pattern and
// thread, rebuilt when the language or the device zone changes (core:common's ThreadSafeDateFormat).
private class Cached(val locale: Locale, val timeZone: java.util.TimeZone, val format: SimpleDateFormat)

private val perPattern = ConcurrentHashMap<String, ThreadLocal<Cached>>()

internal actual fun formatDateTime(epochMillis: Long, pattern: String, localeTag: String?, timeZoneId: String?): String {
    val locale = localeTag?.let(Locale::forLanguageTag) ?: Locale.getDefault()
    val timeZone = timeZoneId?.let(java.util.TimeZone::getTimeZone) ?: java.util.TimeZone.getDefault()
    val perThread = perPattern.getOrPut(pattern) { ThreadLocal() }
    val cached = perThread.get()?.takeIf { it.locale == locale && it.timeZone == timeZone }
        ?: Cached(locale, timeZone, SimpleDateFormat(pattern, locale).also { it.timeZone = timeZone }).also(perThread::set)
    return cached.format.format(Date(epochMillis))
}

/** Before bind() passes the phone's setting, Android assumed 24-hour, as core:common did. */
internal actual fun systemUses24HourClock(): Boolean = true
