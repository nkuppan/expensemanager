package com.naveenapps.expensemanager.core.notification.plan

import com.naveenapps.expensemanager.core.model.BudgetTitle
import kotlin.math.abs
import kotlin.math.roundToInt

/** What a notification says: a title, its lines (one, or a list) and an optional summary. */
data class NotificationContent(
    val title: String,
    val lines: List<String>,
    val summary: String = "",
) {
    /** The lines as one body, for platforms without an expandable list. */
    val body: String get() = lines.joinToString("\n")
}

/** One recurring entry added on the day the heads-up is about: its name and formatted amount. */
data class UpcomingEntry(val name: String, val amount: String)

/** One debt due today with an open balance: the person, the formatted amount, and who owes whom. */
data class DueDebt(val person: String, val amount: String, val owesUser: Boolean)

/**
 * What every notification says and when it is worth showing, moved unchanged from Android's
 * workers (OpenSpec change add-ios-notifications, D1). Pure: inputs are already loaded and
 * amounts already formatted, so Android's workers and iOS's planner give the same text.
 */
object NotificationRules {

    /** Within ±5% reads as "about the same" rather than a precise-sounding 2% change. */
    const val SAME_THRESHOLD_PERCENT = 5
    const val BUDGET_WARNING_PERCENT = 80
    const val BUDGET_OVER_PERCENT = 100

    /**
     * The weekly summary from this week's and last week's expense totals, or null when both are
     * empty (nothing to say). [spent] is this week's total, formatted.
     */
    suspend fun weeklySummary(thisTotal: Double, lastTotal: Double, spent: String, text: NotificationText): NotificationContent? {
        if (thisTotal <= 0.0 && lastTotal <= 0.0) return null
        val message = if (lastTotal <= 0.0) {
            text.weeklySummaryFirst(spent)
        } else {
            val change = ((thisTotal - lastTotal) / lastTotal * 100).roundToInt()
            when {
                abs(change) < SAME_THRESHOLD_PERCENT -> text.weeklySummarySame(spent)
                change < 0 -> text.weeklySummaryLess(spent, abs(change))
                else -> text.weeklySummaryMore(spent, change)
            }
        }
        return NotificationContent(text.weeklySummaryTitle(), listOf(message))
    }

    /** The evening heads-up for tomorrow's recurring entries, or null when there are none. */
    suspend fun upcoming(entries: List<UpcomingEntry>, text: NotificationText): NotificationContent? {
        if (entries.isEmpty()) return null
        val single = entries.singleOrNull()
        return if (single != null) {
            NotificationContent(text.upcomingTitleOne(single.name), listOf(text.upcomingBodyOne(single.amount)))
        } else {
            NotificationContent(
                title = text.upcomingTitleMany(entries.size),
                lines = entries.map { text.upcomingLine(it.name, it.amount) },
                summary = text.upcomingBodyMany(),
            )
        }
    }

    /** The morning note for debts due today, or null when none are. */
    suspend fun debtDue(due: List<DueDebt>, text: NotificationText): NotificationContent? {
        if (due.isEmpty()) return null
        val single = due.singleOrNull()
        return NotificationContent(
            title = if (single != null) text.debtDueTitleOne(single.person) else text.debtDueTitleMany(due.size),
            lines = due.map { if (it.owesUser) text.debtDueOwesYou(it.person, it.amount) else text.debtDueYouOwe(it.person, it.amount) },
        )
    }

    /** The alert threshold a budget has reached (80 or 100), or null below 80%. */
    fun budgetThreshold(percent: Float): Int? = when {
        percent >= BUDGET_OVER_PERCENT -> BUDGET_OVER_PERCENT
        percent >= BUDGET_WARNING_PERCENT -> BUDGET_WARNING_PERCENT
        else -> null
    }

    /** The key that marks an alert as sent, so each threshold shows once per budget period. */
    fun budgetAlertKey(budgetId: String, period: String, threshold: Int): String = "$budgetId:$period:$threshold"

    /** The alert for [budget] reaching [threshold]; its name as the budget screens show it. */
    suspend fun budgetAlert(budget: BudgetTitle, threshold: Int, spent: String, limit: String, text: NotificationText): NotificationContent {
        val name = text.budgetName(budget)
        return if (threshold == BUDGET_OVER_PERCENT) {
            NotificationContent(text.budgetOverTitle(name), listOf(text.budgetOverBody(spent, limit)))
        } else {
            NotificationContent(text.budgetWarningTitle(name), listOf(text.budgetWarningBody(spent, limit)))
        }
    }
}
