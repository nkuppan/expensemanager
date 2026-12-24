package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.FeedbackDataStore
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.Insight
import com.naveenapps.expensemanager.core.model.InsightKind
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Shared since OpenSpec change add-ios-notifications: iOS needs the last active day (the reminder
 * skip) and the sent budget alerts to survive a restart. What only the platform knows (install
 * time, update, crash) comes from [AppInstallInfo].
 */
class FeedbackRepositoryImpl(
    private val feedbackDataStore: FeedbackDataStore,
    private val appInstallInfo: AppInstallInfo,
) : FeedbackRepository {

    override suspend fun setTransactionCreated(created: Boolean) {
        feedbackDataStore.increaseTransactionCreatedCount()
        feedbackDataStore.setLastActiveDay(Clock.System.now().toLocalDateIn().toEpochDays().toLong())
    }

    override fun getLastActiveDay(): Flow<Long?> = feedbackDataStore.getLastActiveDay()

    override suspend fun recordNoSpendDay(epochDay: Long) {
        feedbackDataStore.addNoSpendDay(epochDay)
    }

    override fun getShareBannerHiddenUntil(): Flow<Long> = feedbackDataStore.getShareBannerHiddenUntil()

    override suspend fun hideShareBanner(until: Long) {
        feedbackDataStore.hideShareBanner(until)
    }

    override fun getInsights(): Flow<List<Insight>> = feedbackDataStore.getInsights().map { stored ->
        stored.map { Insight(InsightKind.fromStored(it.kind), it.title, it.message, it.postedAt) }
    }

    override suspend fun addInsight(kind: InsightKind, title: String, message: String, postedAt: Long) {
        feedbackDataStore.addInsight(kind.name, title, message, postedAt)
    }

    override fun getNotificationCentreOpenedAt(): Flow<Long> = feedbackDataStore.getNotificationCentreOpenedAt()

    override suspend fun setNotificationCentreOpenedAt(time: Long) {
        feedbackDataStore.setNotificationCentreOpenedAt(time)
    }

    override fun getReminderBannerHiddenUntil(): Flow<Long> = feedbackDataStore.getReminderBannerHiddenUntil()

    override fun getReminderBannerDismissCount(): Flow<Int> = feedbackDataStore.getReminderBannerDismissCount()

    override suspend fun dismissReminderBanner(hiddenUntil: Long) {
        feedbackDataStore.dismissReminderBanner(hiddenUntil)
    }

    override fun getNotificationPermissionAsks(): Flow<Int> = feedbackDataStore.getNotificationPermissionAsks()

    override suspend fun recordNotificationPermissionAsk() {
        feedbackDataStore.recordNotificationPermissionAsk()
    }

    override fun getFirstInstallTime(): Long = appInstallInfo.firstInstallTime() ?: 0L

    override fun getLastSeenWhatsNew(): Flow<String?> = feedbackDataStore.getLastSeenWhatsNew()

    override suspend fun setLastSeenWhatsNew(version: String) {
        feedbackDataStore.setLastSeenWhatsNew(version)
    }

    override fun isFreshInstall(): Boolean = appInstallInfo.isFreshInstall()

    override fun getSentBudgetAlerts(): Flow<Set<String>> = feedbackDataStore.getSentBudgetAlerts()

    override suspend fun markBudgetAlertSent(key: String) {
        feedbackDataStore.addSentBudgetAlert(key)
    }

    override suspend fun setFeedbackDialogShown(shown: Boolean) {
        feedbackDataStore.setFeedbackDialogShown(shown)
    }

    override fun didCrashOnPreviousExecution(): Boolean = appInstallInfo.didCrashOnPreviousExecution()

    override fun getTransactionCreatedCount(): Flow<Int> = feedbackDataStore.getTransactionCreatedCount()

    override fun isFirstSaveCelebrationPending(): Flow<Boolean> = feedbackDataStore.isFirstSaveCelebrationPending()

    override suspend fun setFirstSaveCelebrationPending(pending: Boolean) {
        feedbackDataStore.setFirstSaveCelebrationPending(pending)
    }

    override suspend fun recordSaveTime(minuteOfDay: Int) {
        feedbackDataStore.recordSaveTime(minuteOfDay)
    }

    override fun getRecentSaveMinutes(): Flow<List<Int>> = feedbackDataStore.getRecentSaveMinutes()

    override fun isGettingStartedDismissed(): Flow<Boolean> = feedbackDataStore.isGettingStartedDismissed()

    override suspend fun setGettingStartedDismissed() {
        feedbackDataStore.setGettingStartedDismissed()
    }

    /**
     * First ask: after a few transactions and a few days. One re-ask, much later, once the user
     * is clearly engaged — people's opinion of an app changes as it becomes a habit, and Play
     * itself rate-limits the dialog, so this never turns into nagging. Never after a crash.
     */
    override fun shouldShowFeedbackDialog(): Flow<Boolean> = combine(
        feedbackDataStore.getTransactionCreatedCount(),
        feedbackDataStore.getReviewRequestCount(),
        feedbackDataStore.getReviewRequestedAt(),
    ) { transactionCount, requestCount, lastRequestedAt ->
        if (!appInstallInfo.canAskForReview || didCrashOnPreviousExecution()) return@combine false
        when (requestCount) {
            0 -> transactionCount > MIN_TRANSACTIONS_BEFORE_PROMPT && hasBeenInstalledLongEnough()

            1 ->
                transactionCount >= MIN_TRANSACTIONS_BEFORE_REASK &&
                    Clock.System.now().toEpochMilliseconds() - lastRequestedAt >= MIN_DAYS_BEFORE_REASK * DAY_MILLIS

            else -> false
        }
    }

    // The platform's own install time (Android: PackageManager) rather than our own first-launch
    // timestamp: it's exactly "days since download", survives app updates, and needs no extra state.
    private fun hasBeenInstalledLongEnough(): Boolean {
        val firstInstallTime = appInstallInfo.firstInstallTime() ?: return false
        return Clock.System.now().toEpochMilliseconds() - firstInstallTime >= MIN_DAYS_SINCE_INSTALL * DAY_MILLIS
    }

    companion object {
        private const val MIN_TRANSACTIONS_BEFORE_PROMPT = 5
        private const val MIN_DAYS_SINCE_INSTALL = 3L
        private const val MIN_TRANSACTIONS_BEFORE_REASK = 30
        private const val MIN_DAYS_BEFORE_REASK = 90L
        private const val DAY_MILLIS = 24L * 60 * 60 * 1000
    }
}
