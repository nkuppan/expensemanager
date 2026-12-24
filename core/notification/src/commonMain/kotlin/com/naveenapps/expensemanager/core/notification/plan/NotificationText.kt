package com.naveenapps.expensemanager.core.notification.plan

import com.naveenapps.expensemanager.core.model.BudgetTitle

/**
 * The notification texts the shared rules need (OpenSpec change add-ios-notifications, D1/D5).
 * Android implements it with its own resources (`AndroidNotificationText`), so a phone shows
 * exactly what it showed before; iOS with the copies in composeResources, which
 * `NotificationStringsParityTest` keeps identical. Suspending: Compose resources read their strings
 * off the main thread.
 */
interface NotificationText {
    suspend fun reminderTitle(): String
    suspend fun reminderBody(): String

    suspend fun weeklySummaryTitle(): String
    suspend fun weeklySummaryFirst(spent: String): String
    suspend fun weeklySummarySame(spent: String): String
    suspend fun weeklySummaryLess(spent: String, percent: Int): String
    suspend fun weeklySummaryMore(spent: String, percent: Int): String

    suspend fun upcomingTitleOne(name: String): String
    suspend fun upcomingBodyOne(amount: String): String
    suspend fun upcomingTitleMany(count: Int): String
    suspend fun upcomingLine(name: String, amount: String): String
    suspend fun upcomingBodyMany(): String

    suspend fun debtDueTitleOne(name: String): String
    suspend fun debtDueTitleMany(count: Int): String
    suspend fun debtDueOwesYou(name: String, amount: String): String
    suspend fun debtDueYouOwe(name: String, amount: String): String

    /** A budget's name as its alerts show it: the user's own, or the translated automatic one. */
    suspend fun budgetName(title: BudgetTitle): String

    suspend fun budgetWarningTitle(budget: String): String
    suspend fun budgetWarningBody(spent: String, limit: String): String
    suspend fun budgetOverTitle(budget: String): String
    suspend fun budgetOverBody(spent: String, limit: String): String
}
