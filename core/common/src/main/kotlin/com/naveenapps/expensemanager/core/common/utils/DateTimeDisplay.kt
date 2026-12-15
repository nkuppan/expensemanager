package com.naveenapps.expensemanager.core.common.utils

import android.content.Context
import android.text.format.DateFormat
import android.util.Log
import com.naveenapps.expensemanager.core.settings.display.DateTimeDisplaySettings as SharedDateTimeDisplaySettings
import com.naveenapps.expensemanager.core.settings.display.dayKeyToDisplayDate as sharedDayKeyToDisplayDate
import com.naveenapps.expensemanager.core.settings.display.displayTimeOf as sharedDisplayTimeOf
import com.naveenapps.expensemanager.core.settings.display.isDisplay24Hour as sharedIsDisplay24Hour
import com.naveenapps.expensemanager.core.settings.display.toDisplayDate as sharedToDisplayDate
import com.naveenapps.expensemanager.core.settings.display.toDisplayTime as sharedToDisplayTime
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import java.util.Date
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/**
 * The user's date and time formats (Settings → Date format / Time format) for text people read.
 * The rules and the state are shared code in core:settings (`…core.settings.display`, OpenSpec
 * change make-date-time-display-text-multiplatform, design D4); these forward to them so Android
 * callers don't change. Shared (commonMain) code uses core:settings' functions directly.
 */
object DateTimeDisplaySettings {
    /** The current choice; collect it where text is built ahead of drawing (view models). */
    val current: StateFlow<DateTimeFormat> get() = SharedDateTimeDisplaySettings.current

    val isLoaded: Boolean get() = SharedDateTimeDisplaySettings.isLoaded

    /** Follows the saved formats; "system" time format asks the phone (needs a Context). */
    fun bind(context: Context, formats: Flow<DateTimeFormat>, scope: CoroutineScope) {
        val appContext = context.applicationContext
        SharedDateTimeDisplaySettings.bind(
            formats = formats,
            scope = scope,
            systemIs24Hour = { runCatching { DateFormat.is24HourFormat(appContext) }.getOrDefault(true) },
            // Unreadable settings: keep the defaults rather than holding the splash screen.
            onError = { Log.w("DateTimeDisplay", "Couldn't read the date and time formats", it) },
        )
    }

    /** Sets the formats directly: tests, previews and the export equivalence checks. */
    fun set(format: DateTimeFormat, systemIs24Hour: Boolean = true) = SharedDateTimeDisplaySettings.set(format, systemIs24Hour)
}

/** The date in the user's date format, e.g. "30/11/2026" or "Nov 30, 2026". */
fun Instant.toDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String = sharedToDisplayDate(format)

/** A calendar day in the user's date format. */
fun LocalDate.toDisplayDate(
    format: DateFormatType = DateTimeDisplaySettings.current.value.date,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String = sharedToDisplayDate(format, timeZone)

/**
 * A day key ("30/11/2026", see core:foundation's `toDayKey`) in the user's date format. A string
 * that isn't a day key is returned as it is.
 */
fun String.dayKeyToDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String = sharedDayKeyToDisplayDate(format)

/** The time in the user's time format, e.g. "14:05" or "02:05 PM". */
fun Instant.toDisplayTime(format: TimeFormatType = DateTimeDisplaySettings.current.value.time): String = sharedToDisplayTime(format)

/** A time of day (hour 0–23) in the user's time format, for settings like the reminder time. */
fun displayTimeOf(
    hour: Int,
    minute: Int,
    format: TimeFormatType = DateTimeDisplaySettings.current.value.time,
): String = sharedDisplayTimeOf(hour, minute, format)

/** A [Date] in the user's date format (Android-only: java.util.Date). */
fun Date.toDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String = Instant.fromEpochMilliseconds(time).sharedToDisplayDate(format)

/** Whether times show as 24-hour with the user's choice (for time pickers). */
fun isDisplay24Hour(): Boolean = sharedIsDisplay24Hour()
