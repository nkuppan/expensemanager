package com.naveenapps.expensemanager.core.notification

import com.naveenapps.expensemanager.core.notification.plan.NotificationKind

/** The "source" of app_opened when a notification opened the app (values unchanged since Android). */
object NotificationOpenSource {
    const val WEEKLY_SUMMARY = "weekly_summary"
    const val BUDGET_ALERT = "budget_alert"
    const val UPCOMING = "upcoming_payment"
    const val BACKUP_FAILED = "backup_failed"

    /** The daily reminder (Android's AppOpenSource.REMINDER). */
    const val REMINDER = "reminder"
}

/** What tapping a notification does: [source] for analytics, and whether it opens quick add. */
data class NotificationTap(val source: String, val opensQuickAdd: Boolean)

/** The kind of the immediate budget alert (not planned, so not a [NotificationKind]). */
const val BUDGET_ALERT_KIND = "BUDGET_ALERT"

/** The kind of the "automatic backup failed" notification (OpenSpec change add-ios-auto-backup). */
const val AUTO_BACKUP_FAILED_KIND = "AUTO_BACKUP_FAILED"

/**
 * What a tap on a notification of [kind] (a [NotificationKind] name or [BUDGET_ALERT_KIND]) does,
 * as on Android (OpenSpec change add-ios-notification-taps): the reminder opens the add form,
 * everything else opens the app. Null for an unknown kind.
 */
fun notificationTapFor(kind: String): NotificationTap? = when (kind) {
    NotificationKind.DAILY_REMINDER.name -> NotificationTap(NotificationOpenSource.REMINDER, opensQuickAdd = true)

    NotificationKind.WEEKLY_SUMMARY.name -> NotificationTap(NotificationOpenSource.WEEKLY_SUMMARY, opensQuickAdd = false)

    // Android posts both on its "Upcoming payments" channel.
    NotificationKind.UPCOMING_RECURRING.name, NotificationKind.DEBT_DUE.name ->
        NotificationTap(NotificationOpenSource.UPCOMING, opensQuickAdd = false)

    BUDGET_ALERT_KIND -> NotificationTap(NotificationOpenSource.BUDGET_ALERT, opensQuickAdd = false)

    AUTO_BACKUP_FAILED_KIND -> NotificationTap(NotificationOpenSource.BACKUP_FAILED, opensQuickAdd = false)

    else -> null
}
