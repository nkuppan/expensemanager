package com.naveenapps.expensemanager.core.data.repository

import kotlin.test.Test
import kotlin.test.assertEquals

/** The links Android opened before this change (FirebaseSettingsRepositoryImpl's defaults). */
class AppLinksTest {
    @Test
    fun linksAreTheOnesAndroidOpened() {
        assertEquals("https://expensemanager.naveenapps.com/privacy-policy", AppLinks.PRIVACY_URL)
        assertEquals("https://expensemanager.naveenapps.com/terms", AppLinks.TERMS_URL)
        assertEquals("https://expensemanager.naveenapps.com", AppLinks.ABOUT_US_URL)
        assertEquals("https://www.github.com/nkuppan", AppLinks.GITHUB_URL)
        assertEquals("https://www.instagram.com/naveenkumar_kup", AppLinks.INSTAGRAM_URL)
        assertEquals("https://www.twitter.com/naveenkumarn27", AppLinks.TWITTER_URL)
        assertEquals("naveenkumar@naveenapps.com", AppLinks.FEEDBACK_EMAIL)
    }
}
