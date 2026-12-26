package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository
import com.naveenapps.expensemanager.core.repository.ShareRepository
import platform.Foundation.NSURL
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIPrintInteractionController
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Sharing, links and the review prompt on iOS (OpenSpec change add-ios-share-and-links): the
 * system share sheet (Mail is one of its targets), the print panel, the app's web pages, the store
 * page and the app's Settings page. Everything is presented on the main queue from the top-most
 * view controller.
 */
class IosShareRepository(
    private val firebaseSettingsRepository: FirebaseSettingsRepository,
) : ShareRepository {

    override fun sendEmail(filePath: String?) {
        if (filePath != null) {
            share(filePath)
        } else {
            open("mailto:${firebaseSettingsRepository.getFeedbackEmail()}")
        }
    }

    override fun share(filePath: String?) {
        val file = filePath?.let { NSURL.fileURLWithPath(it) } ?: return
        onMain {
            val top = topViewController() ?: return@onMain
            val sheet = UIActivityViewController(activityItems = listOf(file), applicationActivities = null)
            top.presentViewController(sheet, animated = true, completion = null)
        }
    }

    override fun print(filePath: String?) {
        val file = filePath?.let { NSURL.fileURLWithPath(it) } ?: return
        onMain {
            val printer = UIPrintInteractionController.sharedPrintController
            printer.printingItem = file
            printer.presentAnimated(true, completionHandler = null)
        }
    }

    override fun openRateUs() = open(
        if (AppLinks.APP_STORE_ID.isNotEmpty()) {
            "itms-apps://apps.apple.com/app/id${AppLinks.APP_STORE_ID}?action=write-review"
        } else {
            AppLinks.PLAY_STORE_URL
        },
    )

    override suspend fun requestInAppReview() = onMain {
        // iOS decides whether to show it (at most three times a year).
        val scene = UIApplication.sharedApplication.keyWindow?.windowScene as? UIWindowScene ?: return@onMain
        SKStoreReviewController.requestReviewInScene(scene)
    }

    override fun openPrivacy() = open(firebaseSettingsRepository.getPrivacyURL())

    override fun openTerms() = open(firebaseSettingsRepository.getTermsURL())

    override fun openAboutUs() = open(firebaseSettingsRepository.getAboutUsURL())

    override fun openGithub() = open(firebaseSettingsRepository.getGithubURL())

    override fun openInstagram() = open(firebaseSettingsRepository.getInstagramURL())

    override fun openTwitter() = open(firebaseSettingsRepository.getTwitterURL())

    override fun openAppSettings() = open(UIApplicationOpenSettingsURLString)

    private fun open(url: String) {
        val target = NSURL.URLWithString(url) ?: return
        onMain { UIApplication.sharedApplication.openURL(target, emptyMap<Any?, Any>(), null) }
    }

    private fun onMain(block: () -> Unit) = dispatch_async(dispatch_get_main_queue()) { block() }

    private fun topViewController(): UIViewController? {
        var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
        while (true) top = top.presentedViewController ?: return top
    }
}

/** No Remote Config on iOS yet (change add-ios-firebase): the built-in links. */
class IosFirebaseSettingsRepository : FirebaseSettingsRepository {
    override fun getPrivacyURL() = AppLinks.PRIVACY_URL
    override fun getTermsURL() = AppLinks.TERMS_URL
    override fun getAboutUsURL() = AppLinks.ABOUT_US_URL
    override fun getGithubURL() = AppLinks.GITHUB_URL
    override fun getInstagramURL() = AppLinks.INSTAGRAM_URL
    override fun getTwitterURL() = AppLinks.TWITTER_URL
    override fun getFeedbackEmail() = AppLinks.FEEDBACK_EMAIL
}
