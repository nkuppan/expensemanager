package com.naveenapps.expensemanager.core.repository

/**
 * Restarts the app's data layer so a staged restore is swapped in (OpenSpec change
 * add-ios-backup-and-restore). iOS only: Android restarts its process from the Restore screen.
 */
interface AppRestarter {
    fun restart()
}
