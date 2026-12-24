package com.naveenapps.expensemanager.core.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.model.InsightKind
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.notification.plan.NotificationRules
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

/**
 * Sunday-evening "your week in money": this week's spending (Monday to now) against last week's.
 * Silent when there's nothing to say, and respects the daily-reminder switch as the user's
 * "notifications from this app" opt-out.
 */
class WeeklySummaryWorker(
    private val context: Context,
    workerParams: WorkerParameters,
    private val notificationScheduler: NotificationScheduler,
    private val transactionRepository: TransactionRepository,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val analyticsRepository: AnalyticsRepository,
    private val feedbackRepository: FeedbackRepository,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (!notificationScheduler.isReminderSwitchOn()) return Result.success()

        val zone = ZoneId.systemDefault()
        val thisWeekStart = LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val lastWeekStart = thisWeekStart - WEEK_MILLIS
        val now = System.currentTimeMillis()

        val expenses = transactionRepository.getAllTransaction().firstOrNull().orEmpty()
            .filter { it.type == TransactionType.EXPENSE }
        val thisWeek = expenses.filter { it.createdOn.toEpochMilliseconds() in thisWeekStart..now }
        val lastWeek = expenses.filter { it.createdOn.toEpochMilliseconds() in lastWeekStart until thisWeekStart }

        val thisTotal = thisWeek.sumOf { it.amount.amount }
        val lastTotal = lastWeek.sumOf { it.amount.amount }
        if (thisTotal <= 0.0 && lastTotal <= 0.0) return Result.success()

        val currency = getCurrencyUseCase.invoke().first()
        val spent = getFormattedAmountUseCase.invoke(thisTotal, currency).amountString.orEmpty()

        // The wording is the shared rule's (iOS plans the same summary ahead).
        val content = NotificationRules.weeklySummary(thisTotal, lastTotal, spent, AndroidNotificationText(context))
            ?: return Result.success()
        val title = content.title
        val message = content.body
        // Also kept for the notification centre (even without notification permission).
        feedbackRepository.addInsight(InsightKind.WEEKLY_SUMMARY, title, message)
        notificationScheduler.showInsightNotification(
            notificationId = NotificationId.WEEKLY_SUMMARY,
            title = title,
            content = message,
        )
        analyticsRepository.logEvent(AnalyticsEvents.WEEKLY_SUMMARY_SHOWN, emptyMap())
        return Result.success()
    }

    private companion object {
        const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}
