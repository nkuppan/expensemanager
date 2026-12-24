package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Install facts from PackageManager and Crashlytics, as `FeedbackRepositoryImpl` read them before. */
class AndroidAppInstallInfo(
    private val context: Context,
    private val firebaseCrashlytics: FirebaseCrashlytics,
) : AppInstallInfo {

    override fun firstInstallTime(): Long? = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
    }.getOrNull()

    // An update moves lastUpdateTime past firstInstallTime; a fresh install leaves them equal.
    override fun isFreshInstall(): Boolean = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.lastUpdateTime == info.firstInstallTime
    }.getOrDefault(false)

    override fun didCrashOnPreviousExecution(): Boolean = runCatching { firebaseCrashlytics.didCrashOnPreviousExecution() }.getOrDefault(false)

    override val canAskForReview: Boolean = true
}
