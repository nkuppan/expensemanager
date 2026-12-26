package com.naveenapps.expensemanager.core.notification

import com.naveenapps.expensemanager.core.notification.plan.NotificationKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NotificationTapTest {
    @Test
    fun theReminderOpensQuickAddAndTheRestOpenTheApp() {
        assertEquals(NotificationTap("reminder", true), notificationTapFor(NotificationKind.DAILY_REMINDER.name))
        assertEquals(NotificationTap("weekly_summary", false), notificationTapFor(NotificationKind.WEEKLY_SUMMARY.name))
        assertEquals(NotificationTap("upcoming_payment", false), notificationTapFor(NotificationKind.UPCOMING_RECURRING.name))
        assertEquals(NotificationTap("upcoming_payment", false), notificationTapFor(NotificationKind.DEBT_DUE.name))
        assertEquals(NotificationTap("budget_alert", false), notificationTapFor(BUDGET_ALERT_KIND))
        assertNull(notificationTapFor("SOMETHING_ELSE"))
    }
}
