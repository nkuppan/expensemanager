package com.naveenapps.expensemanager.appshell.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppOpenTrackerTest {

    @Test
    fun aLaunchIsReportedOnce() {
        val tracker = AppOpenTracker()
        tracker.onOpenIntent("reminder")
        assertEquals("reminder", tracker.takeOpenSource(now = 0L))
        assertNull(tracker.takeOpenSource(now = 1_000L))
    }

    @Test
    fun comingBackAfterAWhileIsAResume() {
        val tracker = AppOpenTracker()
        tracker.onOpenIntent(AppOpenTracker.LAUNCHER)
        tracker.takeOpenSource(now = 0L)
        tracker.onStopped(now = 10_000L)
        assertEquals(AppOpenTracker.RESUME, tracker.takeOpenSource(now = 10_000L + AppOpenTracker.OPEN_GRACE_MS))
    }

    @Test
    fun aQuickTripToTheCameraOrShareSheetIsNotAnOpen() {
        val tracker = AppOpenTracker()
        tracker.onOpenIntent(AppOpenTracker.LAUNCHER)
        tracker.takeOpenSource(now = 0L)
        tracker.onStopped(now = 10_000L)
        assertNull(tracker.takeOpenSource(now = 15_000L))
    }

    @Test
    fun aNotificationTapWhileInTheBackgroundReportsTheNotification() {
        val tracker = AppOpenTracker()
        tracker.onOpenIntent(AppOpenTracker.LAUNCHER)
        tracker.takeOpenSource(now = 0L)
        tracker.onStopped(now = 10_000L)
        tracker.onOpenIntent("weekly_summary")
        assertEquals("weekly_summary", tracker.takeOpenSource(now = 12_000L))
    }

    @Test
    fun nothingPendingAndNoBackgroundIsRestored() {
        assertEquals(AppOpenTracker.RESTORED, AppOpenTracker().takeOpenSource(now = 0L))
    }
}
