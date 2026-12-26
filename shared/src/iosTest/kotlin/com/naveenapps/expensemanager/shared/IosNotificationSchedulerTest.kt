package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.notification.NotificationCenter
import com.naveenapps.expensemanager.core.notification.plan.NotificationContent
import com.naveenapps.expensemanager.core.notification.plan.NotificationKind
import com.naveenapps.expensemanager.core.notification.plan.NotificationText
import com.naveenapps.expensemanager.core.notification.plan.PlannedNotification
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.koin.mp.KoinPlatform
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * The iOS scheduler with the real data layer and a recording notification center (OpenSpec change
 * add-ios-notifications, task 2.3): what it plans, and that planning again replaces. The texts are
 * [PlainText]: Compose resources read the screen's environment on the main thread, which a
 * `runBlocking` test holds, so the real texts would wait forever (they are covered by
 * `NotificationStringsParityTest` and the rules' tests).
 */
@OptIn(ExperimentalForeignApi::class)
class IosNotificationSchedulerTest {
    private lateinit var directory: String

    private class RecordingCenter : NotificationCenter {
        var pending: List<PlannedNotification> = emptyList()
        val shown = mutableListOf<Pair<String, NotificationContent>>()

        override suspend fun isAllowed() = true

        override suspend fun replace(plan: List<PlannedNotification>) {
            pending = plan
        }

        override suspend fun showNow(id: String, kind: String, content: NotificationContent) {
            shown += id to content
        }

        override fun remove(id: String) = Unit

        override fun showWhileOpen(onTap: (kind: String) -> Unit) = Unit
    }

    /** Every text is its key, so the test sees which one was used without Compose resources. */
    private object PlainText : NotificationText {
        override suspend fun reminderTitle() = "reminder_title"
        override suspend fun reminderBody() = "reminder_body"
        override suspend fun weeklySummaryTitle() = "weekly_title"
        override suspend fun weeklySummaryFirst(spent: String) = "weekly_first $spent"
        override suspend fun weeklySummarySame(spent: String) = "weekly_same $spent"
        override suspend fun weeklySummaryLess(spent: String, percent: Int) = "weekly_less $spent $percent"
        override suspend fun weeklySummaryMore(spent: String, percent: Int) = "weekly_more $spent $percent"
        override suspend fun upcomingTitleOne(name: String) = "upcoming_one $name"
        override suspend fun upcomingBodyOne(amount: String) = "upcoming_body $amount"
        override suspend fun upcomingTitleMany(count: Int) = "upcoming_many $count"
        override suspend fun upcomingLine(name: String, amount: String) = "$name $amount"
        override suspend fun upcomingBodyMany() = "upcoming_body_many"
        override suspend fun debtDueTitleOne(name: String) = "debt_one $name"
        override suspend fun debtDueTitleMany(count: Int) = "debt_many $count"
        override suspend fun debtDueOwesYou(name: String, amount: String) = "owes_you $name $amount"
        override suspend fun debtDueYouOwe(name: String, amount: String) = "you_owe $name $amount"
        override suspend fun budgetName(title: BudgetTitle) = title.toString()
        override suspend fun budgetWarningTitle(budget: String) = "warning $budget"
        override suspend fun budgetWarningBody(spent: String, limit: String) = "warning_body $spent $limit"
        override suspend fun budgetOverTitle(budget: String) = "over $budget"
        override suspend fun budgetOverBody(spent: String, limit: String) = "over_body $spent $limit"
    }

    @BeforeTest
    fun createDirectory() {
        directory = NSTemporaryDirectory() + "notifications-" + Uuid.random().toString()
        SharedApp.startIn(directory)
    }

    @AfterTest
    fun stopAndClean() {
        SharedApp.stop()
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    private fun scheduler(center: NotificationCenter): IosNotificationScheduler {
        val koin = KoinPlatform.getKoin()
        return IosNotificationScheduler(
            reminderTimeRepository = koin.get(),
            feedbackRepository = koin.get(),
            transactionRepository = koin.get(),
            getRecurringTransactionsUseCase = koin.get(),
            getDebtBalancesUseCase = koin.get(),
            getBudgetsUseCase = koin.get(),
            getCurrencyUseCase = koin.get(),
            getFormattedAmountUseCase = koin.get(),
            processRecurringTransactionsUseCase = koin.get(),
            analyticsRepository = koin.get(),
            text = PlainText,
            center = center,
        )
    }

    @Test
    fun theDailyReminderIsPlannedForAWeekWithItsText() = runBlocking {
        val center = RecordingCenter()
        KoinPlatform.getKoin().get<ReminderTimeRepository>().setReminderOn(true)
        scheduler(center).replan()
        val reminders = center.pending.filter { it.kind == NotificationKind.DAILY_REMINDER }
        assertEquals(7, reminders.size)
        assertTrue(reminders.all { it.content == NotificationContent("reminder_title", listOf("reminder_body")) })
        assertTrue(center.pending.size <= 64)
    }

    @Test
    fun switchingTheReminderOffRemovesThem() = runBlocking {
        val center = RecordingCenter()
        val reminderTime = KoinPlatform.getKoin().get<ReminderTimeRepository>()
        val scheduler = scheduler(center)
        reminderTime.setReminderOn(true)
        scheduler.replan()
        reminderTime.setReminderOn(false)
        scheduler.replan()
        assertTrue(center.pending.none { it.kind == NotificationKind.DAILY_REMINDER })
    }

    @Test
    fun loggingSomethingDropsTodaysReminder() = runBlocking {
        val center = RecordingCenter()
        KoinPlatform.getKoin().get<ReminderTimeRepository>().setReminderOn(true)
        val scheduler = scheduler(center)
        KoinPlatform.getKoin().get<FeedbackRepository>().setTransactionCreated(true)
        scheduler.replan()
        val today = Clock.System.now().toLocalDateIn()
        assertFalse(center.pending.any { it.id == "reminder-$today" })
        assertEquals(center.pending.map { it.id }.distinct(), center.pending.map { it.id })
    }
}
