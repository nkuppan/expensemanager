package com.naveenapps.expensemanager.core.notification

import android.content.Context
import android.text.format.DateFormat
import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.core.notification.plan.NotificationText
import java.text.SimpleDateFormat
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

/** The shared rules' texts from Android's resources, so phones show exactly what they did before. */
class AndroidNotificationText(private val context: Context) : NotificationText {
    override suspend fun reminderTitle() = context.getString(R.string.reminder_notification_title)
    override suspend fun reminderBody() = context.getString(R.string.reminder_notification_body)
    override suspend fun weeklySummaryTitle() = context.getString(R.string.weekly_summary_title)
    override suspend fun weeklySummaryFirst(spent: String) = context.getString(R.string.weekly_summary_first, spent)
    override suspend fun weeklySummarySame(spent: String) = context.getString(R.string.weekly_summary_same, spent)
    override suspend fun weeklySummaryLess(spent: String, percent: Int) = context.getString(R.string.weekly_summary_less, spent, percent)
    override suspend fun weeklySummaryMore(spent: String, percent: Int) = context.getString(R.string.weekly_summary_more, spent, percent)
    override suspend fun upcomingTitleOne(name: String) = context.getString(R.string.upcoming_alert_title_one, name)
    override suspend fun upcomingBodyOne(amount: String) = context.getString(R.string.upcoming_alert_body_one, amount)
    override suspend fun upcomingTitleMany(count: Int) = context.resources.getQuantityString(R.plurals.upcoming_alert_title_many, count, count)
    override suspend fun upcomingLine(name: String, amount: String) = context.getString(R.string.upcoming_alert_line, name, amount)
    override suspend fun upcomingBodyMany() = context.getString(R.string.upcoming_alert_body_many)
    override suspend fun debtDueTitleOne(name: String) = context.getString(R.string.debt_due_title_one, name)
    override suspend fun debtDueTitleMany(count: Int) = context.getString(R.string.debt_due_title_many, count)
    override suspend fun debtDueOwesYou(name: String, amount: String) = context.getString(R.string.debt_due_owes_you, name, amount)
    override suspend fun debtDueYouOwe(name: String, amount: String) = context.getString(R.string.debt_due_you_owe, name, amount)
    override suspend fun budgetName(title: BudgetTitle): String = when (title) {
        is BudgetTitle.Custom -> title.name

        BudgetTitle.ThisMonth -> context.getString(R.string.budget_alert_name_this_month)

        BudgetTitle.ThisYear -> context.getString(R.string.budget_alert_name_this_year)

        is BudgetTitle.Month -> {
            // As feature:budget's month-year text: the locale's best "MMMM yyyy" pattern.
            val locale = context.resources.configuration.locales[0]
            val month = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "MMMMyyyy"), locale)
                .format(title.firstDay.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds())
            context.getString(R.string.budget_alert_name_period, month)
        }

        is BudgetTitle.Period -> context.getString(R.string.budget_alert_name_period, title.label)
    }

    override suspend fun budgetWarningTitle(budget: String) = context.getString(R.string.budget_alert_warning_title, budget)
    override suspend fun budgetWarningBody(spent: String, limit: String) = context.getString(R.string.budget_alert_warning_body, spent, limit)
    override suspend fun budgetOverTitle(budget: String) = context.getString(R.string.budget_alert_over_title, budget)
    override suspend fun budgetOverBody(spent: String, limit: String) = context.getString(R.string.budget_alert_over_body, spent, limit)
}
