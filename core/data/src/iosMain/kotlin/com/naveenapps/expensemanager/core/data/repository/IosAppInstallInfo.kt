package com.naveenapps.expensemanager.core.data.repository

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDate
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileCreationDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.timeIntervalSince1970

/**
 * Install facts on iOS: the app's Documents folder is created at install and kept on update, so
 * its creation date is the install time; a fresh install is the first launch that finds no
 * marker in the user defaults. No crash reporting yet (change add-ios-firebase); the App Store
 * review prompt is asked under the shared rule (change add-ios-share-and-links).
 */
@OptIn(ExperimentalForeignApi::class)
class IosAppInstallInfo : AppInstallInfo {

    private val freshInstall: Boolean by lazy {
        val defaults = NSUserDefaults.standardUserDefaults
        val seen = defaults.boolForKey(LAUNCHED_KEY)
        if (!seen) defaults.setBool(true, LAUNCHED_KEY)
        !seen
    }

    override fun firstInstallTime(): Long? {
        val documents = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).firstOrNull()
            as? platform.Foundation.NSURL ?: return null
        val path = documents.path ?: return null
        val created = NSFileManager.defaultManager.attributesOfItemAtPath(path, null)?.get(NSFileCreationDate) as? NSDate
            ?: return null
        return (created.timeIntervalSince1970 * 1000).toLong()
    }

    override fun isFreshInstall(): Boolean = freshInstall

    override fun didCrashOnPreviousExecution(): Boolean = false

    override val canAskForReview: Boolean = true

    private companion object {
        const val LAUNCHED_KEY = "em_launched_before"
    }
}
