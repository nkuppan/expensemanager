package com.naveenapps.expensemanager.core.notification

import com.naveenapps.expensemanager.core.repository.AutoBackupScheduler
import com.naveenapps.expensemanager.core.repository.BudgetAlertTrigger
import com.naveenapps.expensemanager.core.repository.ReminderScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.worker
import org.koin.dsl.module

val NotificationModule = module {
    worker {
        DebtDueWorker(
            context = androidContext(),
            workerParams = get(),
            getDebtBalancesUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            reminderTimeRepository = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
        )
    }
    single<NotificationScheduler> {
        NotificationScheduler(
            context = androidContext(),
            reminderTimeRepository = get(),
        )
    }
    single<AutoBackupScheduler> { AutoBackupSchedulerImpl(context = androidContext()) }
    // The transaction screen asks for budget checks through this interface (core:repository).
    single<BudgetAlertTrigger> { get<NotificationScheduler>() }
    // The Reminder screen (feature:reminder) schedules through this interface (core:repository).
    single<ReminderScheduler> { get<NotificationScheduler>() }
    worker {
        WeeklySummaryWorker(
            context = androidContext(),
            workerParams = get(),
            notificationScheduler = get(),
            transactionRepository = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            analyticsRepository = get(),
            feedbackRepository = get(),
        )
    }
    worker {
        AutoBackupWorker(
            context = androidContext(),
            workerParams = get(),
            autoBackupRepository = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
            cloudBackupRepository = get(),
        )
    }
    worker {
        RecurringTransactionWorker(
            context = androidContext(),
            workerParams = get(),
            processRecurringTransactionsUseCase = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
        )
    }
    worker {
        BudgetAlertWorker(
            context = androidContext(),
            workerParams = get(),
            notificationScheduler = get(),
            getBudgetsUseCase = get(),
            feedbackRepository = get(),
            analyticsRepository = get(),
        )
    }
    worker {
        UpcomingRecurringWorker(
            context = androidContext(),
            workerParams = get(),
            getRecurringTransactionsUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            reminderTimeRepository = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
        )
    }
    worker {
        NotificationWorker(
            context = androidContext(),
            workerParams = get(),
            notificationScheduler = get(),
            feedbackRepository = get(),
            analyticsRepository = get(),
            reminderQuickLog = get(),
        )
    }
    single {
        ReminderQuickLog(
            context = androidContext(),
            getFrequentTransactionsUseCase = get(),
            findCategoryByIdUseCase = get(),
            findAccountByIdUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            addTransactionUseCase = get(),
            deleteTransactionUseCase = get(),
            transactionRepository = get(),
            feedbackRepository = get(),
            budgetAlertTrigger = get(),
            analyticsRepository = get(),
        )
    }
}
