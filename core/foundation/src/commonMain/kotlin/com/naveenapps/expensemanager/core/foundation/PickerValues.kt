package com.naveenapps.expensemanager.core.foundation

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

// Values the shared pickers in core:designsystem read and write (OpenSpec change
// move-remaining-designsystem-components-to-common, design D3). They replace core:common helpers
// of the same meaning; SharedHelpersEquivalenceTest (core:designsystem, androidHostTest) pins
// them against those, so picked dates and stored colour strings don't change.

/**
 * A date picker's selection (milliseconds at UTC midnight of the picked day) as the start of that
 * day in [zone]. Same result as core:common's `Long.toExactStartOfTheDayInstant()`.
 */
fun Long.toStartOfDayInstant(zone: TimeZone = TimeZone.currentSystemDefault()): Instant = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date.atStartOfDayIn(zone)

/** Month of the year (1–12) of this instant in [zone]. Same as core:common's `Instant.toMonth()`. */
fun Instant.monthNumberIn(zone: TimeZone = TimeZone.currentSystemDefault()): Int = toLocalDateTime(zone).month.number

/** Calendar year of this instant in [zone]. Same as core:common's `Instant.toYearInt()`. */
fun Instant.yearIn(zone: TimeZone = TimeZone.currentSystemDefault()): Int = toLocalDateTime(zone).year

/** The month (1–12) it is now in [zone]; the month picker's default. */
fun currentMonthNumber(clock: Clock = Clock.System, zone: TimeZone = TimeZone.currentSystemDefault()): Int = clock.now().monthNumberIn(zone)

/** The year it is now in [zone]; the month and year pickers' default. */
fun currentYear(clock: Clock = Clock.System, zone: TimeZone = TimeZone.currentSystemDefault()): Int = clock.now().yearIn(zone)

/**
 * An ARGB colour as the `#RRGGBB` string categories and accounts store (upper case, alpha
 * dropped). Same output as core:common's `Int.toColorString()`.
 */
fun Int.toColorHexString(): String = "#" + (this and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

/**
 * Parses a stored colour the way Android's `Color.parseColor` does: `#RRGGBB` (opaque),
 * `#AARRGGBB`, or one of Android's colour names (case-insensitive). Anything else throws
 * [IllegalArgumentException], as on Android.
 */
fun String.parseColorInt(): Int {
    if (startsWith("#")) {
        val digits = substring(1)
        val value = digits.toLongOrNull(16)
        require(value != null && (digits.length == 6 || digits.length == 8)) { "Unknown color" }
        return if (digits.length == 6) (value or 0xFF000000L).toInt() else value.toInt()
    }
    return requireNotNull(ANDROID_COLOR_NAMES[lowercase()]) { "Unknown color" }
}

/**
 * A stored colour as an ARGB `Int`, or [default] when it is missing or doesn't parse. Same result
 * as core:designsystem's Android `getColorValue` with a black default (OpenSpec change
 * make-date-time-display-text-multiplatform, design D5).
 */
fun String?.parseColorIntOr(default: Int): Int = if (isNullOrEmpty()) default else runCatching { parseColorInt() }.getOrDefault(default)

/** An ARGB colour as `#AARRGGBB`, upper case: what `String.format("#%08X", argb)` gives. */
fun Int.toArgbHexString(): String = "#" + (toLong() and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')

/** Opaque black, `getColorValue`'s fallback. */
const val COLOR_BLACK: Int = -0x1000000

// android.graphics.Color's name table (sColorNameMap), for stored values written by name.
private val ANDROID_COLOR_NAMES: Map<String, Int> = mapOf(
    "black" to 0xFF000000.toInt(),
    "darkgray" to 0xFF444444.toInt(),
    "gray" to 0xFF888888.toInt(),
    "lightgray" to 0xFFCCCCCC.toInt(),
    "white" to 0xFFFFFFFF.toInt(),
    "red" to 0xFFFF0000.toInt(),
    "green" to 0xFF00FF00.toInt(),
    "blue" to 0xFF0000FF.toInt(),
    "yellow" to 0xFFFFFF00.toInt(),
    "cyan" to 0xFF00FFFF.toInt(),
    "magenta" to 0xFFFF00FF.toInt(),
    "aqua" to 0xFF00FFFF.toInt(),
    "fuchsia" to 0xFFFF00FF.toInt(),
    "darkgrey" to 0xFF444444.toInt(),
    "grey" to 0xFF888888.toInt(),
    "lightgrey" to 0xFFCCCCCC.toInt(),
    "lime" to 0xFF00FF00.toInt(),
    "maroon" to 0xFF800000.toInt(),
    "navy" to 0xFF000080.toInt(),
    "olive" to 0xFF808000.toInt(),
    "purple" to 0xFF800080.toInt(),
    "silver" to 0xFFC0C0C0.toInt(),
    "teal" to 0xFF008080.toInt(),
)
