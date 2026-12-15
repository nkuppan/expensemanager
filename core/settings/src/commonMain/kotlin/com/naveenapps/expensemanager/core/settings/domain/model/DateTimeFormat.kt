package com.naveenapps.expensemanager.core.settings.domain.model

/**
 * How full dates are shown on screen and in CSV/PDF exports (Settings → Date format). Stored by
 * name, so adding or reordering entries never changes a saved choice; never rename one.
 *
 * [pattern] is a Unicode date pattern, read the same way by java.text on Android and
 * NSDateFormatter on iOS. Numeric patterns always use Western digits (like the app's keys);
 * patterns with [usesMonthName] follow the app's language ("30 Nov 2026", "30 нояб. 2026").
 */
enum class DateFormatType(val pattern: String, val usesMonthName: Boolean) {
    /** 30/11/2026: the app's original on-screen format. */
    DAY_MONTH_YEAR_SLASH("dd/MM/yyyy", usesMonthName = false),

    /** 11/30/2026 */
    MONTH_DAY_YEAR_SLASH("MM/dd/yyyy", usesMonthName = false),

    /** 2026-11-30 (ISO 8601) */
    YEAR_MONTH_DAY_DASH("yyyy-MM-dd", usesMonthName = false),

    /** 30.11.2026 */
    DAY_MONTH_YEAR_DOT("dd.MM.yyyy", usesMonthName = false),

    /** 30 Nov 2026 */
    DAY_SHORT_MONTH_YEAR("d MMM yyyy", usesMonthName = true),

    /** Nov 30, 2026 */
    SHORT_MONTH_DAY_YEAR("MMM d, yyyy", usesMonthName = true),

    /** November 30, 2026: the original CSV/PDF export format. */
    LONG_MONTH_DAY_YEAR("MMMM dd, yyyy", usesMonthName = true),
    ;

    companion object {
        val DEFAULT = DAY_MONTH_YEAR_SLASH

        /** The saved name, or [DEFAULT] when nothing (or something unknown) is saved. */
        fun fromStored(name: String?): DateFormatType = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

/**
 * How times are shown (Settings → Time format). [SYSTEM] follows the phone's 12/24-hour setting.
 * 12-hour until the user picks another. Stored by name; never rename an entry.
 */
enum class TimeFormatType(val pattern: String?, val usesDayPeriod: Boolean) {
    SYSTEM(pattern = null, usesDayPeriod = false),

    /** 02:05 PM */
    TWELVE_HOUR(pattern = "hh:mm a", usesDayPeriod = true),

    /** 14:05 */
    TWENTY_FOUR_HOUR(pattern = "HH:mm", usesDayPeriod = false),
    ;

    companion object {
        val DEFAULT = TWELVE_HOUR

        fun fromStored(name: String?): TimeFormatType = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

/** The user's date and time display formats together. */
data class DateTimeFormat(
    val date: DateFormatType = DateFormatType.DEFAULT,
    val time: TimeFormatType = TimeFormatType.DEFAULT,
)
