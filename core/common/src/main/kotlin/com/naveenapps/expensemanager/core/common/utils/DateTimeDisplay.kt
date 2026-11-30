package com.naveenapps.expensemanager.core.common.utils

import android.content.Context
import android.text.format.DateFormat
import android.util.Log
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

/**
 * The user's date and time formats (Settings → Date format / Time format) for text people read:
 * screens, CSV and PDF exports. Keys and stored values never go through here; they keep the fixed
 * formats of DateUtils.kt and core:foundation's DateKeys.kt, so a change of setting can't break
 * grouping, matching or parsing.
 *
 * [bind] (at app start) keeps the saved choice here; every format call reads it, so a change shows
 * the next time a screen is drawn. The splash screen stays up until [isLoaded], so the first screen
 * never draws with the default format first.
 */
object DateTimeDisplaySettings {

    private val _current = MutableStateFlow(DateTimeFormat())

    /** The current choice; collect it where text is built ahead of drawing (view models). */
    val current: StateFlow<DateTimeFormat> = _current.asStateFlow()

    @Volatile
    var isLoaded: Boolean = false
        private set

    @Volatile
    private var systemIs24Hour: () -> Boolean = { true }

    fun bind(context: Context, formats: Flow<DateTimeFormat>, scope: CoroutineScope) {
        val appContext = context.applicationContext
        systemIs24Hour = { runCatching { DateFormat.is24HourFormat(appContext) }.getOrDefault(true) }
        formats
            .onEach {
                _current.value = it
                isLoaded = true
            }
            .catch {
                // Unreadable settings: keep the defaults rather than holding the splash screen.
                Log.w("DateTimeDisplay", "Couldn't read the date and time formats", it)
                isLoaded = true
            }
            .launchIn(scope)
    }

    /** Sets the formats directly: tests, previews and the export equivalence checks. */
    fun set(format: DateTimeFormat, systemIs24Hour: Boolean = true) {
        this.systemIs24Hour = { systemIs24Hour }
        _current.value = format
        isLoaded = true
    }

    internal fun is24Hour(type: TimeFormatType): Boolean = when (type) {
        TimeFormatType.SYSTEM -> systemIs24Hour()
        TimeFormatType.TWELVE_HOUR -> false
        TimeFormatType.TWENTY_FOUR_HOUR -> true
    }
}

// One cached formatter per pattern. Numeric patterns are pinned to Locale.US (Western digits, as
// the app has always shown them); month names and AM/PM follow the app's language. The same
// choices as DateUtils.kt, so the original formats come out byte for byte the same.
private val formatters = ConcurrentHashMap<String, ThreadSafeDateFormat>()

private fun formatterFor(pattern: String, localized: Boolean): ThreadSafeDateFormat = formatters.getOrPut("$localized|$pattern") {
    ThreadSafeDateFormat(pattern, fixedLocale = if (localized) null else Locale.US)
}

/** The date in the user's date format, e.g. "30/11/2026" or "Nov 30, 2026". */
fun Instant.toDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String =
    formatterFor(format.pattern, format.usesMonthName).get().format(Date(toEpochMilliseconds()))

/** A calendar day in the user's date format. */
fun LocalDate.toDisplayDate(
    format: DateFormatType = DateTimeDisplaySettings.current.value.date,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String = atStartOfDayIn(timeZone).toDisplayDate(format)

/**
 * A day key ("30/11/2026", see core:foundation's `toDayKey`) in the user's date format. A string
 * that isn't a day key is returned as it is.
 */
fun String.dayKeyToDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String {
    val parts = split("/").mapNotNull { it.toIntOrNull() }
    if (parts.size != 3) return this
    val (day, month, year) = parts
    return runCatching { LocalDate(year, month, day).toDisplayDate(format) }.getOrDefault(this)
}

/** The time in the user's time format, e.g. "14:05" or "02:05 PM". */
fun Instant.toDisplayTime(format: TimeFormatType = DateTimeDisplaySettings.current.value.time): String =
    timeFormatterFor(format).get().format(Date(toEpochMilliseconds()))

/** A time of day (hour 0–23) in the user's time format, for settings like the reminder time. */
fun displayTimeOf(
    hour: Int,
    minute: Int,
    format: TimeFormatType = DateTimeDisplaySettings.current.value.time,
): String {
    val calendar = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, hour)
        set(java.util.Calendar.MINUTE, minute)
    }
    return timeFormatterFor(format).get().format(calendar.time)
}

private fun timeFormatterFor(format: TimeFormatType): ThreadSafeDateFormat {
    val resolved = if (DateTimeDisplaySettings.is24Hour(format)) TimeFormatType.TWENTY_FOUR_HOUR else TimeFormatType.TWELVE_HOUR
    return formatterFor(resolved.pattern!!, resolved.usesDayPeriod)
}

/** A [Date] in the user's date format. */
fun Date.toDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String =
    formatterFor(format.pattern, format.usesMonthName).get().format(this)

/** Whether times show as 24-hour with the user's choice (for time pickers). */
fun isDisplay24Hour(): Boolean = DateTimeDisplaySettings.is24Hour(DateTimeDisplaySettings.current.value.time)
