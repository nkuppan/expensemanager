package com.naveenapps.expensemanager.initializer

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import com.naveenapps.expensemanager.appshell.analytics.UserPropertiesTracker
import com.naveenapps.expensemanager.core.common.utils.DateTimeDisplaySettings
import com.naveenapps.expensemanager.core.domain.usecase.recurring.ProcessRecurringTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.ApplyLocaleUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.ApplyThemeUseCase
import com.naveenapps.expensemanager.core.notification.NotificationScheduler
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupScheduler
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import com.naveenapps.expensemanager.widget.observeDataForWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class AppInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        val applyThemeUseCase: ApplyThemeUseCase = GlobalContext.get().get()
        val applyLocaleUseCase: ApplyLocaleUseCase = GlobalContext.get().get()
        val notificationScheduler: NotificationScheduler = GlobalContext.get().get()
        val processRecurringTransactions: ProcessRecurringTransactionsUseCase = GlobalContext.get().get()
        val analyticsRepository: AnalyticsRepository = GlobalContext.get().get()
        val autoBackupRepository: AutoBackupRepository = GlobalContext.get().get()
        val autoBackupScheduler: AutoBackupScheduler = GlobalContext.get().get()

        // The user's date and time formats, read once here and kept current (DateTimeDisplay.kt).
        DateTimeDisplaySettings.bind(
            context = context,
            formats = GlobalContext.get().get<DateTimeFormatSettingRepository>().getDateTimeFormat(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
        )

        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            applyThemeUseCase.invoke()
            applyLocaleUseCase.invoke()
            // Before rescheduling (which moves the due time on): did the last reminder never run?
            notificationScheduler.findMissedReminder()?.let { lateMinutes ->
                analyticsRepository.logEvent(
                    AnalyticsEvents.REMINDER_MISSED,
                    mapOf(
                        AnalyticsParams.LATE_MINUTES to lateMinutes.toString(),
                        // Blocked by a setting now, or the job just never ran (battery savers).
                        AnalyticsParams.REASON to (
                            notificationScheduler.reminderBlockReason()?.analyticsValue ?: REASON_NOT_RUN
                            ),
                    ),
                )
            }
            notificationScheduler.checkAndRestartReminder()
            notificationScheduler.scheduleWeeklySummary()
            notificationScheduler.scheduleRecurringTransactions()
            notificationScheduler.checkAndScheduleUpcomingAlert()
            notificationScheduler.scheduleDebtDueCheck()
        }
        observeDataForWidget(context, CoroutineScope(SupervisorJob() + Dispatchers.IO))

        // Behaviour user properties (transactions logged, reminder on, budget, widget, ...).
        GlobalContext.get().get<UserPropertiesTracker>().start(CoroutineScope(SupervisorJob() + Dispatchers.IO))

        // Re-creates the automatic backup schedule if it's on but WorkManager lost it. KEEP
        // leaves an existing schedule untouched, so app starts never delay the next backup.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { autoBackupRepository.getSettings().first() }
                .onFailure { Log.w("AppInitializer", "Couldn't read automatic backup settings", it) }
                .getOrNull()
                ?.takeIf { it.isEnabled }
                ?.let { autoBackupScheduler.schedule(it.frequency, replaceExisting = false) }
        }

        // Off the main thread: due recurring transactions are in place by the time Home loads
        // its data (Room flows pick them up either way).
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            val created = runCatching { processRecurringTransactions.invoke() }
                .onFailure { Log.w("AppInitializer", "Recurring transactions failed", it) }
                .getOrDefault(0)
            if (created > 0) {
                notificationScheduler.checkBudgetsSoon()
                analyticsRepository.logEvent(
                    AnalyticsEvents.RECURRING_GENERATED,
                    mapOf(AnalyticsParams.COUNT to created.toString(), AnalyticsParams.SOURCE to "app_start"),
                )
            }
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = listOf(
        KoinInitializer::class.java,
    )
}

private const val REASON_NOT_RUN = "not_run"
