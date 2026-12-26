package com.naveenapps.expensemanager.appshell.lock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether the user has unlocked the app since it was opened, and the rule that locks it again
 * (OpenSpec change add-ios-app-lock, D1): one copy for Android and iOS. Times are a monotonic
 * clock in milliseconds (Android's `elapsedRealtime`, iOS's system uptime).
 */
class AppLockState {

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    // When the app last left the foreground while unlocked.
    private var backgroundedAt: Long? = null

    fun onAuthenticated() {
        _isAuthenticated.value = true
    }

    /** The app went to the background (not a configuration change). */
    fun onBackgrounded(now: Long) {
        if (_isAuthenticated.value) {
            backgroundedAt = now
        }
    }

    /**
     * The app came back. Locks again if it stayed in the background for [RELOCK_TIMEOUT_MS] or
     * longer; the short grace period keeps quick trips to the camera, photos or a file picker
     * from asking to unlock again.
     */
    fun onForegrounded(now: Long) {
        val leftAt = backgroundedAt ?: return
        backgroundedAt = null
        if (now - leftAt >= RELOCK_TIMEOUT_MS) {
            _isAuthenticated.value = false
        }
    }

    companion object {
        const val RELOCK_TIMEOUT_MS = 30_000L
    }
}
