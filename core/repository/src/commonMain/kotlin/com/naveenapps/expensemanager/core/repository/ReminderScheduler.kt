package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.ReminderHealth

/** What the Reminder screen asks of the platform's scheduler (Android: WorkManager and alarms). */
interface ReminderScheduler {
    /** Sets (or moves) the daily reminder to the saved time. */
    suspend fun setReminder()

    fun cancelReminder()

    /** The evening heads-up before a weekly, monthly or yearly recurring entry. */
    fun scheduleUpcomingAlert()

    fun cancelUpcomingAlert()

    /** Re-arms the daily reminder when notifications are allowed (after a permission change or an update). */
    suspend fun checkAndRestartReminder()

    /** Whether the daily reminder is actually reaching the user, and why not. */
    suspend fun reminderHealth(): ReminderHealth
}
