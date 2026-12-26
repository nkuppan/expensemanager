package com.naveenapps.expensemanager.core.data.repository

/**
 * The app's links and feedback address (OpenSpec change add-ios-share-and-links): the defaults
 * that Remote Config can override, shared so Android and iOS open the same pages.
 */
object AppLinks {
    const val PRIVACY_URL: String = "https://expensemanager.naveenapps.com/privacy-policy"
    const val TERMS_URL: String = "https://expensemanager.naveenapps.com/terms"
    const val ABOUT_US_URL: String = "https://expensemanager.naveenapps.com"
    const val GITHUB_URL: String = "https://www.github.com/nkuppan"
    const val INSTAGRAM_URL: String = "https://www.instagram.com/naveenkumar_kup"
    const val TWITTER_URL: String = "https://www.twitter.com/naveenkumarn27"
    const val FEEDBACK_EMAIL: String = "naveenkumar@naveenapps.com"

    /** The Play page; iOS opens it until the App Store listing exists (change add-ios-app). */
    const val PLAY_STORE_URL: String = "https://play.google.com/store/apps/details?id=com.naveenapps.expensemanager"

    /** Set once the App Store listing exists (change add-ios-app); empty until then. */
    const val APP_STORE_ID: String = ""
}
