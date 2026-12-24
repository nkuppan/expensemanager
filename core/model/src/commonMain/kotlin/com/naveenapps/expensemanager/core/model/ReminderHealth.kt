package com.naveenapps.expensemanager.core.model

/** Why the daily reminder wasn't shown; logged as the "reason" of reminder_not_shown / _missed. */
enum class ReminderBlock(val analyticsValue: String) {
    REMINDER_OFF("reminder_off"),
    PERMISSION_DENIED("permission_denied"),
    APP_NOTIFICATIONS_OFF("app_notifications_off"),
    CHANNEL_OFF("channel_off"),
    ERROR("error"),
}

/** The daily reminder's delivery state, for the Reminder screen. */
data class ReminderHealth(
    /** When the reminder last ran (shown, or skipped because the day was already logged). */
    val lastRunAt: Long?,
    /** A setting that stops it from showing, or null. */
    val block: ReminderBlock?,
    /** Battery optimisation applies to the app, so some phones may not run it on time. */
    val isBatteryOptimised: Boolean,
)
