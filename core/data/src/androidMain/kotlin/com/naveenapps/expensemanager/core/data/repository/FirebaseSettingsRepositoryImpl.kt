package com.naveenapps.expensemanager.core.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository

class FirebaseSettingsRepositoryImpl(
    private val firebaseRemoteConfig: FirebaseRemoteConfig?,
) : FirebaseSettingsRepository {

    override fun getPrivacyURL(): String = value("privacy_url").ifBlank {
        DEFAULT_PRIVACY_URL
    }

    override fun getTermsURL(): String = value("terms_url").ifBlank {
        DEFAULT_TERMS_URL
    }

    override fun getAboutUsURL(): String = value("about_us_url").ifBlank {
        DEFAULT_ABOUT_US_URL
    }

    override fun getGithubURL(): String = value("github_url").ifBlank {
        DEFAULT_GITHUB_URL
    }

    override fun getInstagramURL(): String = value("instagram_url").ifBlank {
        DEFAULT_INSTAGRAM_URL
    }

    override fun getTwitterURL(): String = value("twitter_url").ifBlank {
        DEFAULT_TWITTER_URL
    }

    override fun getFeedbackEmail(): String = value("feedback_email").ifBlank {
        DEFAULT_FEEDBACK_EMAIL
    }

    /** A Remote Config value, or blank (so the built-in default is used) if Firebase fails. */
    private fun value(key: String): String = runCatching { firebaseRemoteConfig?.getString(key).orEmpty() }.getOrDefault("")

    companion object {
        private const val DEFAULT_PRIVACY_URL: String =
            "https://expensemanager.naveenapps.com/privacy-policy"
        private const val DEFAULT_TERMS_URL: String =
            "https://expensemanager.naveenapps.com/terms"
        private const val DEFAULT_ABOUT_US_URL: String = "https://expensemanager.naveenapps.com"
        private const val DEFAULT_GITHUB_URL: String = "https://www.github.com/nkuppan"
        private const val DEFAULT_INSTAGRAM_URL: String =
            "https://www.instagram.com/naveenkumar_kup"
        private const val DEFAULT_TWITTER_URL: String = "https://www.twitter.com/naveenkumarn27"
        private const val DEFAULT_FEEDBACK_EMAIL: String = "naveenkumar@naveenapps.com"
    }
}
