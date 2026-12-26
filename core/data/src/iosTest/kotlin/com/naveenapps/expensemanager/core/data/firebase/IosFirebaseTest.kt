package com.naveenapps.expensemanager.core.data.firebase

import com.naveenapps.expensemanager.core.data.repository.AppLinks
import com.naveenapps.expensemanager.core.data.repository.IosAppInstallInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** OpenSpec change add-ios-firebase: what reaches Firebase from the iOS repositories. */
class IosFirebaseTest {

    private class RecordingAnalytics : AnalyticsSink {
        val events = mutableListOf<Pair<String, Map<String, String>>>()
        val properties = mutableMapOf<String, String?>()

        override fun logEvent(name: String, params: Map<String, String>) {
            events += name to params
        }

        override fun setUserProperty(name: String, value: String?) {
            properties[name] = value
        }
    }

    @Test
    fun moneyParametersNeverReachFirebase() {
        val sink = RecordingAnalytics()
        IosAnalyticsRepository(sink).logEvent("transaction_saved", mapOf("type" to "expense", "amount" to "250", "total_balance" to "9000"))

        assertEquals(listOf("transaction_saved" to mapOf("type" to "expense")), sink.events)
    }

    @Test
    fun moneyUserPropertiesAreDroppedAndValuesCapped() {
        val sink = RecordingAnalytics()
        val analytics = IosAnalyticsRepository(sink)
        analytics.setUserProperty("budget_amount", "500")
        analytics.setUserProperty("reminder_on", "x".repeat(50))

        assertEquals(mapOf<String, String?>("reminder_on" to "x".repeat(36)), sink.properties)
    }

    @Test
    fun screensAreFirebaseScreenViews() {
        val sink = RecordingAnalytics()
        IosAnalyticsRepository(sink).setCurrentScreen("Home")

        assertEquals(listOf("screen_view" to mapOf("screen_name" to "Home", "screen_class" to "Home")), sink.events)
    }

    @Test
    fun withoutFirebaseNothingIsSentAndNothingFails() {
        val analytics = IosAnalyticsRepository(null)
        analytics.trackAppOpenEvent()
        analytics.setUserProperty("reminder_on", "true")
        assertEquals(AppLinks.PRIVACY_URL, IosFirebaseSettingsRepository(null).getPrivacyURL())
        assertFalse(IosAppInstallInfo(null).didCrashOnPreviousExecution())
    }

    @Test
    fun remoteConfigOverridesTheBuiltInLinksUnlessBlank() {
        val settings = IosFirebaseSettingsRepository { key -> if (key == "privacy_url") "https://example.com/privacy" else "" }

        assertEquals("https://example.com/privacy", settings.getPrivacyURL())
        assertEquals(AppLinks.TERMS_URL, settings.getTermsURL())
    }

    @Test
    fun aFailingSdkCostsOnlyTheValue() {
        val settings = IosFirebaseSettingsRepository { error("Remote Config not ready") }
        assertEquals(AppLinks.FEEDBACK_EMAIL, settings.getFeedbackEmail())
        assertTrue(IosAppInstallInfo { true }.didCrashOnPreviousExecution())
    }
}
