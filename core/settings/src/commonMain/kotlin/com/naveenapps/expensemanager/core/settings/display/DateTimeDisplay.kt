package com.naveenapps.expensemanager.core.settings.display

import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import kotlin.concurrent.Volatile
import kotlin.time.Clock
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * The user's date and time formats (Settings → Date format / Time format) for text people read:
 * screens, CSV and PDF exports. Keys and stored values never go through here; they keep the fixed
 * formats of core:foundation's DateKeys.kt, so a change of setting can't break grouping, matching
 * or parsing.
 *
 * Shared by Android and iOS (OpenSpec change make-date-time-display-text-multiplatform, design
 * D1); each platform formats with its own formatter through [formatDateTime]. [bind] (at app
 * start) keeps the saved choice here; every format call reads it, so a change shows the next time a
 * screen is drawn. Android's splash screen stays up until [isLoaded].
 */
object DateTimeDisplaySettings {
    private val _current = MutableStateFlow(DateTimeFormat())

    /** The current choice; collect it where text is built ahead of drawing (view models). */
    val current: StateFlow<DateTimeFormat> = _current.asStateFlow()

    @Volatile
    var isLoaded: Boolean = false
        private set

    @Volatile
    private var systemIs24Hour: () -> Boolean = ::systemUses24HourClock

    /**
     * Follows [formats] in [scope]. [systemIs24Hour] answers "system" time format: Android passes
     * the phone's setting (it needs a Context); iOS uses the locale's clock. Unreadable settings
     * keep the defaults and still count as loaded, so the splash screen never waits forever.
     */
    fun bind(
        formats: Flow<DateTimeFormat>,
        scope: CoroutineScope,
        systemIs24Hour: () -> Boolean = ::systemUses24HourClock,
        onError: (Throwable) -> Unit = {},
    ) {
        this.systemIs24Hour = systemIs24Hour
        formats
            .onEach {
                _current.value = it
                isLoaded = true
            }
            .catch {
                onError(it)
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

    fun is24Hour(type: TimeFormatType): Boolean = when (type) {
        TimeFormatType.SYSTEM -> systemIs24Hour()
        TimeFormatType.TWELVE_HOUR -> false
        TimeFormatType.TWENTY_FOUR_HOUR -> true
    }
}

/**
 * Formats [epochMillis] with [pattern] (Unicode date-format pattern letters). [localeTag] null is
 * the app's current language (month names, AM/PM); numeric patterns pass [WESTERN_DIGITS] so
 * every language shows Western digits, as the app always has. [timeZoneId] null is the device's
 * zone, the only value the app passes; tests pass "UTC". Android: SimpleDateFormat; iOS:
 * NSDateFormatter (design D2, D3).
 */
internal expect fun formatDateTime(epochMillis: Long, pattern: String, localeTag: String?, timeZoneId: String?): String

/** Whether the device shows a 24-hour clock when nothing else says so (the "system" time format). */
internal expect fun systemUses24HourClock(): Boolean

/** Locale for numeric patterns: Android's Locale.US, iOS's en_US_POSIX. */
internal const val WESTERN_DIGITS = "en-US"

internal fun formatDate(epochMillis: Long, format: DateFormatType, timeZoneId: String? = null): String = formatDateTime(epochMillis, format.pattern, if (format.usesMonthName) null else WESTERN_DIGITS, timeZoneId)

internal fun formatTime(epochMillis: Long, format: TimeFormatType, timeZoneId: String? = null): String {
    val resolved = if (DateTimeDisplaySettings.is24Hour(format)) TimeFormatType.TWENTY_FOUR_HOUR else TimeFormatType.TWELVE_HOUR
    return formatDateTime(epochMillis, resolved.pattern!!, if (resolved.usesDayPeriod) null else WESTERN_DIGITS, timeZoneId)
}

/** The date in the user's date format, e.g. "30/11/2026" or "Nov 30, 2026". */
fun Instant.toDisplayDate(format: DateFormatType = DateTimeDisplaySettings.current.value.date): String = formatDate(toEpochMilliseconds(), format)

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
fun Instant.toDisplayTime(format: TimeFormatType = DateTimeDisplaySettings.current.value.time): String = formatTime(toEpochMilliseconds(), format)

/** A time of day (hour 0–23) in the user's time format, for settings like the reminder time. */
fun displayTimeOf(
    hour: Int,
    minute: Int,
    format: TimeFormatType = DateTimeDisplaySettings.current.value.time,
): String {
    val zone = TimeZone.currentSystemDefault()
    val today = Clock.System.now().toLocalDateTime(zone).date
    return LocalDateTime(today, LocalTime(hour, minute)).toInstant(zone).toDisplayTime(format)
}

/** Whether times show as 24-hour with the user's choice (for time pickers). */
fun isDisplay24Hour(): Boolean = DateTimeDisplaySettings.is24Hour(DateTimeDisplaySettings.current.value.time)
