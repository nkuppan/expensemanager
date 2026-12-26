package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.data.firebase.AnalyticsSink
import com.naveenapps.expensemanager.core.data.firebase.CrashSink
import com.naveenapps.expensemanager.core.data.firebase.RemoteConfigSink
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The Firebase iOS SDK, implemented in Swift (OpenSpec change add-ios-firebase): Analytics,
 * Crashlytics and Remote Config with plain values only. The app sets [SharedApp.firebase] before
 * [SharedApp.start] when it has a GoogleService-Info.plist. Money-like analytics parameters are
 * dropped in Kotlin before they get here (AnalyticsPrivacy), as on Android.
 */
interface FirebaseBridge {
    fun logEvent(name: String, params: Map<String, String>)

    /** Null clears the property. */
    fun setUserProperty(name: String, value: String?)

    /** A Remote Config value, or "" when unset or not fetched yet. */
    fun remoteConfigString(key: String): String

    fun didCrashOnPreviousExecution(): Boolean
}

/** The core:data sinks over [bridge], or none without Firebase. */
internal fun firebaseModule(bridge: FirebaseBridge?): Module = module {
    if (bridge != null) {
        single<AnalyticsSink> {
            object : AnalyticsSink {
                override fun logEvent(name: String, params: Map<String, String>) = bridge.logEvent(name, params)

                override fun setUserProperty(name: String, value: String?) = bridge.setUserProperty(name, value)
            }
        }
        single<RemoteConfigSink> { RemoteConfigSink { bridge.remoteConfigString(it) } }
        single<CrashSink> { CrashSink { bridge.didCrashOnPreviousExecution() } }
    }
}
