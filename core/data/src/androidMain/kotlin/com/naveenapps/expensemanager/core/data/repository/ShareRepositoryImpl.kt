package com.naveenapps.expensemanager.core.data.repository

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import com.naveenapps.expensemanager.core.common.utils.openAppSettings
import com.naveenapps.expensemanager.core.common.utils.openEmailOption
import com.naveenapps.expensemanager.core.common.utils.openEmailToOption
import com.naveenapps.expensemanager.core.common.utils.openPrintOption
import com.naveenapps.expensemanager.core.common.utils.openRateUs
import com.naveenapps.expensemanager.core.common.utils.openShareOption
import com.naveenapps.expensemanager.core.common.utils.openWebPage
import com.naveenapps.expensemanager.core.repository.FirebaseSettingsRepository
import com.naveenapps.expensemanager.core.repository.ShareRepository
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

class ShareRepositoryImpl(
    val context: Context,
    private val firebaseSettingsRepository: FirebaseSettingsRepository,
) : ShareRepository {

    override fun sendEmail(filePath: String?) {
        filePath?.let {
            context.openEmailOption(File(it))
        } ?: run {
            openEmailToOption(context, firebaseSettingsRepository.getFeedbackEmail())
        }
    }

    override fun share(filePath: String?) {
        filePath?.let {
            context.openShareOption(File(it))
        }
    }

    override fun print(filePath: String?) {
        filePath?.let {
            context.openPrintOption(File(it))
        }
    }

    override fun openRateUs() {
        context.openRateUs()
    }

    override suspend fun requestInAppReview() {
        // `context` is normally an Activity here (this repository is Activity-scoped in
        // KoinActivityModule.kt), which `launchReview` requires. Guard anyway in case this
        // ever resolves from the app-scoped registration instead, and never let a failure here
        // (no network, Play throttling it, etc.) surface to the user.
        val activity = context as? Activity ?: return
        try {
            val reviewManager = ReviewManagerFactory.create(context)
            val reviewInfo = reviewManager.requestReview()
            reviewManager.launchReview(activity, reviewInfo)
        } catch (e: CancellationException) {
            // The screen went away: let the coroutine stop instead of carrying on.
            throw e
        } catch (e: Exception) {
            // Not installed from Play, no Play Store, offline or throttled: no review this time.
            Log.i(TAG, "In-app review unavailable: ${e.message}")
        }
    }

    override fun openPrivacy() {
        context.openWebPage(firebaseSettingsRepository.getPrivacyURL())
    }

    override fun openTerms() {
        context.openWebPage(firebaseSettingsRepository.getTermsURL())
    }

    override fun openAboutUs() {
        context.openWebPage(firebaseSettingsRepository.getAboutUsURL())
    }

    override fun openGithub() {
        context.openWebPage(firebaseSettingsRepository.getGithubURL())
    }

    override fun openInstagram() {
        context.openWebPage(firebaseSettingsRepository.getInstagramURL())
    }

    override fun openTwitter() {
        context.openWebPage(firebaseSettingsRepository.getTwitterURL())
    }

    override fun openAppSettings() {
        context.openAppSettings()
    }

    private companion object {
        const val TAG = "Share"
    }
}
