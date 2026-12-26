package com.naveenapps.expensemanager.core.data.firebase

import com.naveenapps.expensemanager.core.data.repository.AppLinks
import com.naveenapps.expensemanager.core.repository.AnalyticsPrivacy
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository

// Firebase on iOS (OpenSpec change add-ios-firebase): the Firebase iOS SDK is Swift-side, so the
// Kotlin repositories talk to it through these small sinks (plain values only). `:shared` adapts the
// Swift bridges to them; without Firebase (no GoogleService-Info.plist, tests) there is no sink and
// nothing is sent.

/** Firebase Analytics. */
interface AnalyticsSink {
    fun logEvent(name: String, params: Map<String, String>)

    fun setUserProperty(name: String, value: String?)
}

/** Firebase Remote Config: a string value, blank when unset. */
fun interface RemoteConfigSink {
    fun string(key: String): String
}

/** Crashlytics. */
fun interface CrashSink {
    fun didCrashOnPreviousExecution(): Boolean
}

/**
 * Analytics on iOS, with Android's rules: [AnalyticsPrivacy] drops money-like parameters and user
 * properties before anything reaches Firebase, and a failure only costs the event.
 */
class IosAnalyticsRepository(private val sink: AnalyticsSink?) : AnalyticsRepository {

    override fun trackAppOpenEvent() {
        setUserProperties()
        logEvent(EVENT_APP_OPEN, emptyMap())
    }

    override fun logEvent(eventName: String, params: Map<String, String>) {
        val allowed = AnalyticsPrivacy.filter(params)
        safely { sink?.logEvent(eventName, allowed) }
    }

    override fun setCurrentScreen(screenName: String) {
        // Firebase's standard screen_view, as on Android (single window, no automatic screens).
        safely { sink?.logEvent(EVENT_SCREEN_VIEW, mapOf(PARAM_SCREEN_NAME to screenName, PARAM_SCREEN_CLASS to screenName)) }
    }

    // Android clears four old device properties here; iOS never set them.
    override fun setUserProperties() = Unit

    override fun setUserProperty(name: String, value: String?) {
        if (AnalyticsPrivacy.isBlocked(name)) return
        safely { sink?.setUserProperty(name, value?.take(MAX_USER_PROPERTY_VALUE)) }
    }

    private inline fun safely(block: () -> Unit) {
        runCatching(block)
    }

    companion object {
        const val EVENT_APP_OPEN = "app_open"
        const val EVENT_SCREEN_VIEW = "screen_view"
        const val PARAM_SCREEN_NAME = "screen_name"
        const val PARAM_SCREEN_CLASS = "screen_class"
        private const val MAX_USER_PROPERTY_VALUE = 36
    }
}

/** Android's Remote Config keys, falling back to the built-in links ([AppLinks]) when blank. */
class IosFirebaseSettingsRepository(private val remoteConfig: RemoteConfigSink?) : FirebaseSettingsRepository {
    override fun getPrivacyURL() = value("privacy_url").ifBlank { AppLinks.PRIVACY_URL }
    override fun getTermsURL() = value("terms_url").ifBlank { AppLinks.TERMS_URL }
    override fun getAboutUsURL() = value("about_us_url").ifBlank { AppLinks.ABOUT_US_URL }
    override fun getGithubURL() = value("github_url").ifBlank { AppLinks.GITHUB_URL }
    override fun getInstagramURL() = value("instagram_url").ifBlank { AppLinks.INSTAGRAM_URL }
    override fun getTwitterURL() = value("twitter_url").ifBlank { AppLinks.TWITTER_URL }
    override fun getFeedbackEmail() = value("feedback_email").ifBlank { AppLinks.FEEDBACK_EMAIL }

    private fun value(key: String): String = runCatching { remoteConfig?.string(key) }.getOrNull().orEmpty()
}
