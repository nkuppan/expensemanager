package com.naveenapps.expensemanager.core.notification.plan

import com.naveenapps.expensemanager.core.model.BudgetTitle

/** English texts as Android's values/strings.xml has them, for the shared rules' tests. */
object FakeNotificationText : NotificationText {
    override suspend fun reminderTitle() = "Logged today's spending?"
    override suspend fun reminderBody() = "It only takes a few seconds. Tap to add an expense."
    override suspend fun weeklySummaryTitle() = "Your week in money"
    override suspend fun weeklySummaryFirst(spent: String) = "You spent $spent this week. Keep logging to compare with next week."
    override suspend fun weeklySummarySame(spent: String) = "You spent $spent this week, about the same as last week."
    override suspend fun weeklySummaryLess(spent: String, percent: Int) = "You spent $spent this week, $percent% less than last week. Nice work!"
    override suspend fun weeklySummaryMore(spent: String, percent: Int) = "You spent $spent this week, $percent% more than last week."
    override suspend fun upcomingTitleOne(name: String) = "Tomorrow: $name"
    override suspend fun upcomingBodyOne(amount: String) = "$amount will be added automatically."
    override suspend fun upcomingTitleMany(count: Int) = "$count recurring entries tomorrow"
    override suspend fun upcomingLine(name: String, amount: String) = "$name · $amount"
    override suspend fun upcomingBodyMany() = "They'll be added automatically."
    override suspend fun debtDueTitleOne(name: String) = "Due today: $name"
    override suspend fun debtDueTitleMany(count: Int) = "$count debts due today"
    override suspend fun debtDueOwesYou(name: String, amount: String) = "$name owes you $amount"
    override suspend fun debtDueYouOwe(name: String, amount: String) = "You owe $name $amount"
    override suspend fun budgetName(title: BudgetTitle) = when (title) {
        is BudgetTitle.Custom -> title.name
        BudgetTitle.ThisMonth -> "This month's budget"
        BudgetTitle.ThisYear -> "This year's budget"
        is BudgetTitle.Month -> "${title.firstDay.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${title.firstDay.year} budget"
        is BudgetTitle.Period -> "${title.label} budget"
    }
    override suspend fun budgetWarningTitle(budget: String) = "$budget is at 80%"
    override suspend fun budgetWarningBody(spent: String, limit: String) = "You have spent $spent of $limit. Time to slow down a little."
    override suspend fun budgetOverTitle(budget: String) = "$budget is over budget"
    override suspend fun budgetOverBody(spent: String, limit: String) = "You have spent $spent of your $limit budget."
}
