package com.naveenapps.expensemanager.core.notification.di

import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.repository.BudgetAlertTrigger
import com.naveenapps.expensemanager.core.repository.ReminderScheduler
import org.koin.dsl.module

/** iOS's notifications (OpenSpec change add-ios-notifications): one scheduler for both interfaces. */
val NotificationIosModule = module {
    single {
        IosNotificationScheduler(
            reminderTimeRepository = get(),
            feedbackRepository = get(),
            transactionRepository = get(),
            getRecurringTransactionsUseCase = get(),
            getDebtBalancesUseCase = get(),
            getBudgetsUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            processRecurringTransactionsUseCase = get(),
            analyticsRepository = get(),
        )
    }
    single<ReminderScheduler> { get<IosNotificationScheduler>() }
    single<BudgetAlertTrigger> { get<IosNotificationScheduler>() }
}
