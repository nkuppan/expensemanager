package com.naveenapps.expensemanager.core.notification

import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.core.notification.plan.NotificationText
import com.naveenapps.expensemanager.core.notification.resources.Res
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_name_period
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_name_this_month
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_name_this_year
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_over_body
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_over_title
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_warning_body
import com.naveenapps.expensemanager.core.notification.resources.budget_alert_warning_title
import com.naveenapps.expensemanager.core.notification.resources.debt_due_owes_you
import com.naveenapps.expensemanager.core.notification.resources.debt_due_title_many
import com.naveenapps.expensemanager.core.notification.resources.debt_due_title_one
import com.naveenapps.expensemanager.core.notification.resources.debt_due_you_owe
import com.naveenapps.expensemanager.core.notification.resources.reminder_notification_body
import com.naveenapps.expensemanager.core.notification.resources.reminder_notification_title
import com.naveenapps.expensemanager.core.notification.resources.upcoming_alert_body_many
import com.naveenapps.expensemanager.core.notification.resources.upcoming_alert_body_one
import com.naveenapps.expensemanager.core.notification.resources.upcoming_alert_line
import com.naveenapps.expensemanager.core.notification.resources.upcoming_alert_title_many
import com.naveenapps.expensemanager.core.notification.resources.upcoming_alert_title_one
import com.naveenapps.expensemanager.core.notification.resources.weekly_summary_first
import com.naveenapps.expensemanager.core.notification.resources.weekly_summary_less
import com.naveenapps.expensemanager.core.notification.resources.weekly_summary_more
import com.naveenapps.expensemanager.core.notification.resources.weekly_summary_same
import com.naveenapps.expensemanager.core.notification.resources.weekly_summary_title
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970

/**
 * The notification texts from core:notification's Compose resources, in the app's language. Compose
 * resources only fill numbered arguments, so Android's `%%` (a literal %) is turned into `%` here.
 */
class IosNotificationText : NotificationText {

    private suspend fun text(resource: StringResource, vararg args: Any): String = getString(resource, *args).replace("%%", "%")

    override suspend fun reminderTitle() = text(Res.string.reminder_notification_title)
    override suspend fun reminderBody() = text(Res.string.reminder_notification_body)
    override suspend fun weeklySummaryTitle() = text(Res.string.weekly_summary_title)
    override suspend fun weeklySummaryFirst(spent: String) = text(Res.string.weekly_summary_first, spent)
    override suspend fun weeklySummarySame(spent: String) = text(Res.string.weekly_summary_same, spent)
    override suspend fun weeklySummaryLess(spent: String, percent: Int) = text(Res.string.weekly_summary_less, spent, percent)
    override suspend fun weeklySummaryMore(spent: String, percent: Int) = text(Res.string.weekly_summary_more, spent, percent)
    override suspend fun upcomingTitleOne(name: String) = text(Res.string.upcoming_alert_title_one, name)
    override suspend fun upcomingBodyOne(amount: String) = text(Res.string.upcoming_alert_body_one, amount)
    override suspend fun upcomingTitleMany(count: Int) = getPluralString(Res.plurals.upcoming_alert_title_many, count, count)
    override suspend fun upcomingLine(name: String, amount: String) = text(Res.string.upcoming_alert_line, name, amount)
    override suspend fun upcomingBodyMany() = text(Res.string.upcoming_alert_body_many)
    override suspend fun debtDueTitleOne(name: String) = text(Res.string.debt_due_title_one, name)
    override suspend fun debtDueTitleMany(count: Int) = text(Res.string.debt_due_title_many, count)
    override suspend fun debtDueOwesYou(name: String, amount: String) = text(Res.string.debt_due_owes_you, name, amount)
    override suspend fun debtDueYouOwe(name: String, amount: String) = text(Res.string.debt_due_you_owe, name, amount)

    override suspend fun budgetName(title: BudgetTitle): String = when (title) {
        is BudgetTitle.Custom -> title.name

        BudgetTitle.ThisMonth -> text(Res.string.budget_alert_name_this_month)

        BudgetTitle.ThisYear -> text(Res.string.budget_alert_name_this_year)

        is BudgetTitle.Month -> {
            // The locale's own "MMMM yyyy" order, as feature:budget's iOS text.
            val formatter = NSDateFormatter().apply {
                locale = NSLocale.currentLocale
                setLocalizedDateFormatFromTemplate("MMMMyyyy")
            }
            val seconds = title.firstDay.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds() / 1000.0
            text(Res.string.budget_alert_name_period, formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(seconds)))
        }

        is BudgetTitle.Period -> text(Res.string.budget_alert_name_period, title.label)
    }

    override suspend fun budgetWarningTitle(budget: String) = text(Res.string.budget_alert_warning_title, budget)
    override suspend fun budgetWarningBody(spent: String, limit: String) = text(Res.string.budget_alert_warning_body, spent, limit)
    override suspend fun budgetOverTitle(budget: String) = text(Res.string.budget_alert_over_title, budget)
    override suspend fun budgetOverBody(spent: String, limit: String) = text(Res.string.budget_alert_over_body, spent, limit)
}
