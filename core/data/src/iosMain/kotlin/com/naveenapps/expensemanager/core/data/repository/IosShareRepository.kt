package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository
import com.naveenapps.expensemanager.core.repository.ShareRepository
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRect
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSURL
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIDevice
import platform.UIKit.UIPrintInteractionController
import platform.UIKit.UIUserInterfaceIdiomPad
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Sharing, links and the review prompt on iOS (OpenSpec change add-ios-share-and-links): the
 * system share sheet (Mail is one of its targets), the print panel, the app's web pages, the store
 * page and the app's Settings page. Everything is presented on the main queue from the top-most
 * view controller.
 */
@OptIn(ExperimentalForeignApi::class)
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
            // iPad shows the sheet as a popover, which crashes without an anchor (OpenSpec change add-ios-app).
            sheet.popoverPresentationController?.let { popover ->
                popover.sourceView = top.view
                popover.sourceRect = centreOf(top)
                popover.permittedArrowDirections = 0uL
            }
            top.presentViewController(sheet, animated = true, completion = null)
        }
    }

    override fun print(filePath: String?) {
        val file = filePath?.let { NSURL.fileURLWithPath(it) } ?: return
        onMain {
            val printer = UIPrintInteractionController.sharedPrintController
            printer.printingItem = file
            val top = topViewController()
            if (UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPad && top != null) {
                // iPad: the print options are a popover from a point on the screen.
                printer.presentFromRect(centreOf(top), inView = top.view, animated = true, completionHandler = null)
            } else {
                printer.presentAnimated(true, completionHandler = null)
            }
        }
    }

    // The App Store's review page; until the listing exists, the website (an iOS app may not point
    // to Google Play).
    override fun openRateUs() = open(
        if (AppLinks.APP_STORE_ID.isNotEmpty()) {
            "itms-apps://apps.apple.com/app/id${AppLinks.APP_STORE_ID}?action=write-review"
        } else {
            AppLinks.ABOUT_US_URL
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

    /** A zero-size rect at the centre of [host]'s view: where iPad popovers point. */
    private fun centreOf(host: UIViewController): CValue<CGRect> = host.view.bounds.useContents { CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0) }

    private fun topViewController(): UIViewController? {
        var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
        while (true) top = top.presentedViewController ?: return top
    }
}
