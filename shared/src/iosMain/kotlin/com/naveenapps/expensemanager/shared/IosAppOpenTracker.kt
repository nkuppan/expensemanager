package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.appshell.analytics.AppOpenTracker
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationState

/**
 * app_opened on iOS, with Android's rule (OpenSpec change add-ios-app-opened): a launch is
 * "launcher", a tapped notification reports its own source, and coming back after 30 s or more is
 * "resume". The app becoming active again without going to the background (the Face ID sheet,
 * Control Center, a system alert) is not an open.
 */
internal class IosAppOpenTracker(
    private val analytics: AnalyticsRepository,
    private val notifications: IosNotificationScheduler,
) {
    private val tracker = AppOpenTracker()
    private val observers = mutableListOf<Any>()
    private var scope: CoroutineScope? = null

    private fun now(): Long = (NSProcessInfo.processInfo.systemUptime * 1000).toLong()

    fun start() {
        if (scope != null) return
        // Once per launch, as Android's MainViewModel: Firebase's own "app_open" event.
        analytics.trackAppOpenEvent()
        tracker.onOpenIntent(AppOpenTracker.LAUNCHER)
        val center = NSNotificationCenter.defaultCenter
        val queue = NSOperationQueue.mainQueue
        observers += center.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, queue) { _ ->
            tracker.onStopped(now())
        }
        observers += center.addObserverForName(UIApplicationDidBecomeActiveNotification, null, queue) { _ ->
            report()
        }
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main).apply {
            launch {
                notifications.taps.filterNotNull().collect { tap ->
                    tracker.onOpenIntent(tap.source)
                    // A tap while the app is already in front opens nothing new on screen, but
                    // Android reports it too (a new intent): report it now.
                    if (UIApplication.sharedApplication.applicationState == UIApplicationState.UIApplicationStateActive) report()
                }
            }
        }
    }

    fun stop() {
        observers.forEach { NSNotificationCenter.defaultCenter.removeObserver(it) }
        observers.clear()
        scope?.cancel()
        scope = null
    }

    private fun report() {
        val source = tracker.takeOpenSource(now()) ?: return
        analytics.logEvent(AnalyticsEvents.APP_OPENED, mapOf(AnalyticsParams.SOURCE to source))
    }
}
