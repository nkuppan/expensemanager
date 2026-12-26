package com.naveenapps.expensemanager.core.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository

class FirebaseSettingsRepositoryImpl(
    private val firebaseRemoteConfig: FirebaseRemoteConfig,
) : FirebaseSettingsRepository {

    override fun getPrivacyURL(): String = value("privacy_url").ifBlank {
        AppLinks.PRIVACY_URL
    }

    override fun getTermsURL(): String = value("terms_url").ifBlank {
        AppLinks.TERMS_URL
    }

    override fun getAboutUsURL(): String = value("about_us_url").ifBlank {
        AppLinks.ABOUT_US_URL
    }

    override fun getGithubURL(): String = value("github_url").ifBlank {
        AppLinks.GITHUB_URL
    }

    override fun getInstagramURL(): String = value("instagram_url").ifBlank {
        AppLinks.INSTAGRAM_URL
    }

    override fun getTwitterURL(): String = value("twitter_url").ifBlank {
        AppLinks.TWITTER_URL
    }

    override fun getFeedbackEmail(): String = value("feedback_email").ifBlank {
        AppLinks.FEEDBACK_EMAIL
    }

    /** A Remote Config value, or blank (so the built-in default is used) if Firebase fails. */
    private fun value(key: String): String = runCatching { firebaseRemoteConfig.getString(key) }.getOrDefault("")
}
