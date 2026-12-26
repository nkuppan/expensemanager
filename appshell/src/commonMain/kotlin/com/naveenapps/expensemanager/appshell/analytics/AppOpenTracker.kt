package com.naveenapps.expensemanager.appshell.analytics

/**
 * Which visits count as an app_opened, and with which "source" (OpenSpec change add-ios-app-opened):
 * one copy for Android and iOS. Times are a monotonic clock in milliseconds. The platform calls
 * [onOpenIntent] for something that opened the app (Android's intents, iOS's launch and notification
 * taps), [onStopped] when the app really goes to the background, and [takeOpenSource] each time it
 * comes to the front; a non-null result is reported.
 */
class AppOpenTracker {

    // What brought the app up, waiting for the next takeOpenSource to report it.
    private var pendingSource: String? = null

    // One report per visit; reset when the app really goes to the background.
    private var isReported = false
    private var stoppedAt: Long? = null

    /** A launch or a new intent (notification, widget, shortcut, share, launcher icon). */
    fun onOpenIntent(source: String) {
        pendingSource = source
        isReported = false
    }

    /** The app went to the background (not a configuration change). */
    fun onStopped(now: Long) {
        isReported = false
        stoppedAt = now
    }

    /**
     * The source to report, or null when this isn't a new open. Coming back without a new intent
     * counts only after [OPEN_GRACE_MS] away, so returning from the camera, scanner, file picker or
     * share sheet isn't counted as opening the app again. With nothing pending and no trip to the
     * background, the app was restored by the system ([RESTORED]).
     */
    fun takeOpenSource(now: Long): String? {
        if (isReported) return null
        isReported = true
        pendingSource?.let {
            pendingSource = null
            stoppedAt = null
            return it
        }
        val leftAt = stoppedAt ?: return RESTORED
        stoppedAt = null
        return if (now - leftAt >= OPEN_GRACE_MS) RESUME else null
    }

    companion object {
        const val OPEN_GRACE_MS = 30_000L

        /** Back to an app already in memory with no new intent. */
        const val RESUME = "resume"

        /** The system restored the app with no intent (Android: the process was killed in the background). */
        const val RESTORED = "restored"

        /** Opened from the home screen icon. */
        const val LAUNCHER = "launcher"
    }
}
