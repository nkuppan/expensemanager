package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.model.CurrencyApiProfile
import com.naveenapps.expensemanager.core.model.Insight
import com.naveenapps.expensemanager.core.model.InsightKind
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.BudgetAlertTrigger
import com.naveenapps.expensemanager.core.repository.ExchangeRateApi
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.SharedReceipt
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// Placeholders for the services Android implements with Firebase, Play, WorkManager and its files,
// so shared ViewModels resolve on iOS (OpenSpec change make-transaction-form-multiplatform, design
// D6). They send nothing, ask for nothing and store nothing on disk. Phase 4 replaces each with the
// real iOS service.

/** No analytics on iOS yet: every event is dropped. */
internal class IosAnalyticsRepository : AnalyticsRepository {
    override fun trackAppOpenEvent() = Unit

    override fun logEvent(eventName: String, params: Map<String, String>) = Unit

    override fun setCurrentScreen(screenName: String) = Unit

    override fun setUserProperties() = Unit

    override fun setUserProperty(name: String, value: String?) = Unit
}

/** No rates are fetched on iOS yet: callers treat the failure as "no rate available". Fixed rates work. */
internal class IosExchangeRateApi : ExchangeRateApi {
    override suspend fun getLatestRates(
        profile: CurrencyApiProfile,
        baseCurrencyCode: String,
    ): Map<String, Double> = throw UnsupportedOperationException("No exchange-rate API on iOS yet")
}

/** No budget alerts on iOS yet (they need notifications). */
internal class IosBudgetAlertTrigger : BudgetAlertTrigger {
    override fun checkBudgetsSoon() = Unit
}

/** Nothing is shared into the app on iOS yet (no share extension). */
internal class IosSharedReceiptRepository : SharedReceiptRepository {
    override fun put(receipt: SharedReceipt) = Unit

    override fun take(): SharedReceipt? = null
}

/**
 * No photos or attachments on iOS in v1 (decided 14 Dec): the shared screens hide them, so saving
 * is never reached; deleting has nothing to delete.
 */
internal class IosImageStorageRepository : ImageStorageRepository {
    override fun createImageCaptureUri(): String = throw UnsupportedOperationException("No camera on iOS yet")

    override suspend fun saveCategoryImage(sourceUri: String): String? = null

    override fun deleteCategoryImage(path: String) = Unit

    override suspend fun saveAccountImage(sourceUri: String): String? = null

    override fun deleteAccountImage(path: String) = Unit

    override suspend fun saveTransactionAttachment(sourceUri: String): String? = null

    override fun deleteTransactionAttachment(path: String) = Unit
}

/**
 * Feedback state for this run only: counts and flags are kept in memory, and the in-app review is
 * never asked for (no App Store review yet). Banners and prompts that read it stay quiet.
 */
internal class IosFeedbackRepository : FeedbackRepository {
    private val installedAt = Clock.System.now().toEpochMilliseconds()
    private val transactionCount = MutableStateFlow(0)
    private val insights = MutableStateFlow<List<Insight>>(emptyList())
    private val saveMinutes = MutableStateFlow<List<Int>>(emptyList())
    private val budgetAlerts = MutableStateFlow<Set<String>>(emptySet())
    private val whatsNew = MutableStateFlow<String?>(null)
    private val celebrationPending = MutableStateFlow(false)
    private val gettingStartedDismissed = MutableStateFlow(false)
    private val lastActiveDay = MutableStateFlow<Long?>(null)
    private val shareBannerHiddenUntil = MutableStateFlow(0L)
    private val notificationCentreOpenedAt = MutableStateFlow(0L)
    private val reminderBannerHiddenUntil = MutableStateFlow(0L)
    private val reminderBannerDismissCount = MutableStateFlow(0)
    private val notificationPermissionAsks = MutableStateFlow(0)

    override suspend fun setTransactionCreated(created: Boolean) {
        if (created) transactionCount.update { it + 1 }
    }

    override suspend fun setFeedbackDialogShown(shown: Boolean) = Unit

    override fun shouldShowFeedbackDialog(): Flow<Boolean> = MutableStateFlow(false)

    override fun getTransactionCreatedCount(): Flow<Int> = transactionCount

    override fun getLastActiveDay(): Flow<Long?> = lastActiveDay

    override suspend fun recordNoSpendDay(epochDay: Long) {
        lastActiveDay.value = epochDay
    }

    override fun getShareBannerHiddenUntil(): Flow<Long> = shareBannerHiddenUntil

    override suspend fun hideShareBanner(until: Long) {
        shareBannerHiddenUntil.value = until
    }

    override fun getInsights(): Flow<List<Insight>> = insights

    override suspend fun addInsight(kind: InsightKind, title: String, message: String, postedAt: Long) = Unit

    override fun getNotificationCentreOpenedAt(): Flow<Long> = notificationCentreOpenedAt

    override suspend fun setNotificationCentreOpenedAt(time: Long) {
        notificationCentreOpenedAt.value = time
    }

    override fun getReminderBannerHiddenUntil(): Flow<Long> = reminderBannerHiddenUntil

    override fun getReminderBannerDismissCount(): Flow<Int> = reminderBannerDismissCount

    override suspend fun dismissReminderBanner(hiddenUntil: Long) {
        reminderBannerHiddenUntil.value = hiddenUntil
        reminderBannerDismissCount.update { it + 1 }
    }

    override fun getNotificationPermissionAsks(): Flow<Int> = notificationPermissionAsks

    override suspend fun recordNotificationPermissionAsk() {
        notificationPermissionAsks.update { it + 1 }
    }

    override fun getFirstInstallTime(): Long = installedAt

    override fun getLastSeenWhatsNew(): Flow<String?> = whatsNew

    override suspend fun setLastSeenWhatsNew(version: String) {
        whatsNew.value = version
    }

    override fun isFreshInstall(): Boolean = true

    override fun getSentBudgetAlerts(): Flow<Set<String>> = budgetAlerts

    override suspend fun markBudgetAlertSent(key: String) {
        budgetAlerts.update { it + key }
    }

    override fun isFirstSaveCelebrationPending(): Flow<Boolean> = celebrationPending

    override suspend fun setFirstSaveCelebrationPending(pending: Boolean) {
        celebrationPending.value = pending
    }

    override suspend fun recordSaveTime(minuteOfDay: Int) {
        saveMinutes.update { (it + minuteOfDay).takeLast(MAX_SAVE_MINUTES) }
    }

    override fun getRecentSaveMinutes(): Flow<List<Int>> = saveMinutes

    override fun isGettingStartedDismissed(): Flow<Boolean> = gettingStartedDismissed

    override suspend fun setGettingStartedDismissed() {
        gettingStartedDismissed.value = true
    }

    override fun didCrashOnPreviousExecution(): Boolean = false

    private companion object {
        const val MAX_SAVE_MINUTES = 30
    }
}
