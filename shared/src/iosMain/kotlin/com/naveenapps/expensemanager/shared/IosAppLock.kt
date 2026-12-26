package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.appshell.lock.AppLockState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSProcessInfo
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UIKit.UIApplicationWillResignActiveNotification
import platform.UIKit.UIBlurEffect
import platform.UIKit.UIBlurEffectStyle
import platform.UIKit.UIView
import platform.UIKit.UIViewAutoresizingFlexibleHeight
import platform.UIKit.UIViewAutoresizingFlexibleWidth
import platform.UIKit.UIVisualEffectView
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * iOS's app lock (OpenSpec change add-ios-app-lock): the shared [AppLockState] driven by the
 * app's background and foreground notifications, Face ID / Touch ID with the passcode as
 * fallback (D2), and a blur over the window in the app switcher (D3) while [hidesContent].
 */
@OptIn(ExperimentalForeignApi::class)
object IosAppLock {

    val state = AppLockState()

    /** App lock or "Hide in app switcher" is on: blur the window while the app is inactive. */
    var hidesContent: Boolean = false

    private var started = false
    private var blurView: UIView? = null
    private var isPrompting = false

    private fun now(): Long = (NSProcessInfo.processInfo.systemUptime * 1000).toLong()

    fun start() {
        if (started) return
        started = true
        val center = NSNotificationCenter.defaultCenter
        val queue = NSOperationQueue.mainQueue
        center.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, queue) { _ ->
            state.onBackgrounded(now())
        }
        center.addObserverForName(UIApplicationWillEnterForegroundNotification, null, queue) { _ ->
            state.onForegrounded(now())
        }
        center.addObserverForName(UIApplicationWillResignActiveNotification, null, queue) { _ ->
            // The Face ID sheet makes the app inactive too; don't blur behind our own prompt.
            if (hidesContent && !isPrompting) showBlur()
        }
        center.addObserverForName(UIApplicationDidBecomeActiveNotification, null, queue) { _ ->
            hideBlur()
        }
    }

    /**
     * Asks for Face ID / Touch ID, or the passcode. With neither set up the app opens, as on
     * Android (no credentials enrolled → no lock).
     */
    fun authenticate(reason: String) {
        if (isPrompting) return
        val context = LAContext()
        if (!context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, error = null)) {
            state.onAuthenticated()
            return
        }
        isPrompting = true
        context.evaluatePolicy(LAPolicyDeviceOwnerAuthentication, localizedReason = reason) { success, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                isPrompting = false
                // Cancelled or failed: the lock screen stays, with its Unlock button.
                if (success) state.onAuthenticated()
            }
        }
    }

    private fun showBlur() {
        if (blurView != null) return
        val window = UIApplication.sharedApplication.keyWindow ?: return
        val view = UIVisualEffectView(effect = UIBlurEffect.effectWithStyle(UIBlurEffectStyle.UIBlurEffectStyleSystemMaterial))
        view.setFrame(window.bounds)
        view.autoresizingMask = UIViewAutoresizingFlexibleWidth or UIViewAutoresizingFlexibleHeight
        window.addSubview(view)
        blurView = view
    }

    private fun hideBlur() {
        blurView?.removeFromSuperview()
        blurView = null
    }
}
