package com.naveenapps.expensemanager.core.data.repository

/** What only the platform knows about this install, for [FeedbackRepositoryImpl]. */
interface AppInstallInfo {
    /** When the app was first installed (epoch millis), or null when it can't be read. */
    fun firstInstallTime(): Long?

    /** True on the first install, false once the app has been updated. */
    fun isFreshInstall(): Boolean

    fun didCrashOnPreviousExecution(): Boolean

    /** Whether the store's in-app review can be asked for (not on iOS yet). */
    val canAskForReview: Boolean
}
