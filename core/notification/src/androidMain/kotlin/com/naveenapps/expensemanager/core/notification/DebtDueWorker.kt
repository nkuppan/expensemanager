package com.naveenapps.expensemanager.core.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.naveenapps.expensemanager.core.domain.usecase.debt.GetDebtBalancesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.DebtPersonBalance
import com.naveenapps.expensemanager.core.model.milliToDouble
import com.naveenapps.expensemanager.core.notification.plan.DueDebt
import com.naveenapps.expensemanager.core.notification.plan.NotificationRules
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import kotlin.math.abs
import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone

/**
 * Runs each morning at [DEBT_DUE_HOUR]: when a debt with an open balance is due today, shows
 * one notification ("Due today: Ravi", "Ravi owes you ₹1,500"), or a list when several are.
 * Uses the "Upcoming payments" channel and its on/off switch. Then schedules tomorrow's check.
 * The amounts appear only in the notification on the phone; analytics gets just a count.
 */
class DebtDueWorker(
    private val context: Context,
    workerParams: WorkerParameters,
    private val getDebtBalancesUseCase: GetDebtBalancesUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val notificationScheduler: NotificationScheduler,
    private val analyticsRepository: AnalyticsRepository,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        try {
            if (reminderTimeRepository.isUpcomingAlertOn().first()) {
                val zone = TimeZone.currentSystemDefault()
                val today = Clock.System.now().toLocalDateIn(zone)
                val due = getDebtBalancesUseCase().first().filter { balance ->
                    !balance.isSettled &&
                        balance.dueDate?.toLocalDateIn(zone) == today
                }
                if (due.isNotEmpty()) {
                    notifyAbout(due)
                    analyticsRepository.logEvent(
                        AnalyticsEvents.DEBT_DUE_REMINDER_SHOWN,
                        mapOf(AnalyticsParams.COUNT to due.size.toString()),
                    )
                }
            }
        } finally {
            notificationScheduler.scheduleDebtDueCheck()
        }
        return Result.success()
    }

    private suspend fun notifyAbout(due: List<DebtPersonBalance>) {
        val currency = getCurrencyUseCase.invoke().first()
        fun entryFor(balance: DebtPersonBalance): DueDebt {
            val amount = getFormattedAmountUseCase(abs(balance.balanceMilli).milliToDouble(), currency)
                .amountString.orEmpty()
            return DueDebt(balance.person.name, amount, balance.owesUser)
        }
        // The wording is the shared rule's (iOS plans the same note ahead).
        val content = NotificationRules.debtDue(due.map(::entryFor), AndroidNotificationText(context)) ?: return
        notificationScheduler.showUpcomingRecurringNotification(
            title = content.title,
            lines = content.lines,
            summary = content.summary,
        )
    }
}
