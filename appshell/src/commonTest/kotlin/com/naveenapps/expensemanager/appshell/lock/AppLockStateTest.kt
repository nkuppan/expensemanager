package com.naveenapps.expensemanager.appshell.lock

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLockStateTest {

    @Test
    fun startsLocked() {
        assertFalse(AppLockState().isAuthenticated.value)
    }

    @Test
    fun aShortTripToTheBackgroundStaysUnlocked() {
        val state = AppLockState()
        state.onAuthenticated()
        state.onBackgrounded(now = 1_000L)
        state.onForegrounded(now = 1_000L + AppLockState.RELOCK_TIMEOUT_MS - 1)
        assertTrue(state.isAuthenticated.value)
    }

    @Test
    fun theTimeoutLocksAgain() {
        val state = AppLockState()
        state.onAuthenticated()
        state.onBackgrounded(now = 1_000L)
        state.onForegrounded(now = 1_000L + AppLockState.RELOCK_TIMEOUT_MS)
        assertFalse(state.isAuthenticated.value)
    }

    @Test
    fun comingBackWithoutLeavingKeepsTheState() {
        val state = AppLockState()
        state.onAuthenticated()
        state.onForegrounded(now = Long.MAX_VALUE)
        assertTrue(state.isAuthenticated.value)
    }

    @Test
    fun leavingWhileLockedIsNotRemembered() {
        val state = AppLockState()
        state.onBackgrounded(now = 0L)
        state.onAuthenticated()
        state.onForegrounded(now = AppLockState.RELOCK_TIMEOUT_MS * 10)
        assertTrue(state.isAuthenticated.value)
    }
}
