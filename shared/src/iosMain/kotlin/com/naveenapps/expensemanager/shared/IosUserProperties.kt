package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesPlatform
import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesTracker
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSBundle
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter

/** iOS's answers for the shared [UserPropertiesTracker] (OpenSpec change add-ios-user-properties). */
internal class IosUserPropertiesPlatform : UserPropertiesPlatform {

    override suspend fun notificationsAllowed(): Boolean {
        // A test binary has no app bundle, which UNUserNotificationCenter needs.
        if (NSBundle.mainBundle.bundleIdentifier == null) return false
        return suspendCancellableCoroutine { continuation ->
            UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                continuation.resume(
                    status == UNAuthorizationStatusAuthorized ||
                        status == UNAuthorizationStatusProvisional ||
                        status == UNAuthorizationStatusEphemeral,
                )
            }
        }
    }

    // No home-screen widget on iOS yet.
    override suspend fun widgetPlaced(): Boolean? = null

    /**
     * A language picked for the app in Settings → the app → Language is written to the app's own
     * defaults as AppleLanguages; without one the app follows the phone.
     */
    override fun appLanguage(): String {
        val bundleId = NSBundle.mainBundle.bundleIdentifier ?: return UserPropertiesTracker.LANGUAGE_SYSTEM
        val chosen = NSUserDefaults.standardUserDefaults.persistentDomainForName(bundleId)
            ?.get("AppleLanguages") as? List<*>
        val tag = chosen?.firstOrNull() as? String ?: return UserPropertiesTracker.LANGUAGE_SYSTEM
        return tag.substringBefore('-').substringBefore('_').ifBlank { UserPropertiesTracker.LANGUAGE_SYSTEM }
    }
}

/** Runs the shared tracker on iOS and refreshes it each time the app comes to the front. */
internal class IosUserPropertiesRunner(private val tracker: UserPropertiesTracker) {
    private var scope: CoroutineScope? = null
    private var observer: Any? = null

    fun start() {
        if (scope != null) return
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main).also { tracker.start(it) }
        observer = NSNotificationCenter.defaultCenter.addObserverForName(
            UIApplicationDidBecomeActiveNotification,
            null,
            NSOperationQueue.mainQueue,
        ) { _ -> tracker.refresh() }
    }

    fun stop() {
        observer?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        observer = null
        scope?.cancel()
        scope = null
    }
}
