package com.naveenapps.expensemanager.core.notification.plan

import com.naveenapps.expensemanager.core.foundation.nextTimeOfDay
import com.naveenapps.expensemanager.core.foundation.nextWeekdayAt
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

enum class NotificationKind { DAILY_REMINDER, WEEKLY_SUMMARY, UPCOMING_RECURRING, DEBT_DUE }

/**
 * A notification to deliver at [at]. [id] is stable per kind and day, so planning again replaces
 * the pending one instead of adding a second.
 */
data class PlannedNotification(
    val id: String,
    val kind: NotificationKind,
    val at: Instant,
    val content: NotificationContent,
)

/** One expense, for the weekly summary: when it was made and how much. */
data class ExpenseAt(val at: Instant, val amount: Double)

/**
 * Everything the planner reads. Formatting is the caller's (currency, number format, category
 * names), so the planner stays pure and testable.
 */
data class NotificationPlanInput(
    val reminderOn: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    /** The day something was last logged (or a no-spend day confirmed): that day's reminder is skipped. */
    val lastActiveDay: LocalDate?,
    val upcomingAlertsOn: Boolean,
    /** Recurring entries added on a given day (shared `rulesAddedOn`), already named and formatted. */
    val upcomingOn: suspend (LocalDate) -> List<UpcomingEntry>,
    /** Debts with an open balance due on a given day, already formatted. */
    val debtsDueOn: suspend (LocalDate) -> List<DueDebt>,
    val expenses: List<ExpenseAt>,
    val formatAmount: (Double) -> String,
)

/**
 * Plans the notifications of the coming days for a platform that can only deliver what was
 * scheduled ahead (iOS; OpenSpec change add-ios-notifications, D1/D2). Same times as Android's
 * workers: the reminder at its set time, the weekly summary on Sunday at 19:00, the upcoming
 * heads-up at 19:00 the evening before, debts due at 10:00. iOS keeps at most 64 pending, so the
 * plan holds at most [MAX_REMINDERS] reminders, one weekly summary and [MAX_ALERTS] alerts.
 */
object NotificationPlanner {

    const val WEEKLY_SUMMARY_HOUR = 19
    const val UPCOMING_ALERT_HOUR = 19
    const val DEBT_DUE_HOUR = 10
    const val MAX_REMINDERS = 7
    const val MAX_ALERTS = 40
    const val IOS_PENDING_LIMIT = 64

    suspend fun plan(
        now: Instant,
        zone: TimeZone,
        input: NotificationPlanInput,
        text: NotificationText,
        days: Int = MAX_ALERTS,
    ): List<PlannedNotification> {
        val reminders = if (input.reminderOn) reminders(now, zone, input, text) else emptyList()
        val weekly = weeklySummary(now, zone, input, text)
        val alerts = if (input.upcomingAlertsOn) alerts(now, zone, input, text, days) else emptyList()
        return (reminders + listOfNotNull(weekly) + alerts.sortedBy { it.at }.take(MAX_ALERTS))
            .sortedBy { it.at }
            .take(IOS_PENDING_LIMIT)
    }

    private suspend fun reminders(now: Instant, zone: TimeZone, input: NotificationPlanInput, text: NotificationText): List<PlannedNotification> {
        val first = now.nextTimeOfDay(input.reminderHour, input.reminderMinute, zone)
        val content = NotificationContent(text.reminderTitle(), listOf(text.reminderBody()))
        return (0 until MAX_REMINDERS).mapNotNull { offset ->
            val day = first.toLocalDateTime(zone).date.plus(offset, DateTimeUnit.DAY)
            // Already logged that day: a reminder then is just noise (Android skips it when it fires).
            if (day == input.lastActiveDay) return@mapNotNull null
            PlannedNotification("reminder-$day", NotificationKind.DAILY_REMINDER, at(day, input.reminderHour, input.reminderMinute, zone), content)
        }
    }

    /**
     * Sunday's summary, worked out now from the expenses saved so far: the app re-plans after
     * every save, so without new entries it says what Android's worker would say when it fires.
     */
    private suspend fun weeklySummary(now: Instant, zone: TimeZone, input: NotificationPlanInput, text: NotificationText): PlannedNotification? {
        val fireAt = now.nextWeekdayAt(DayOfWeek.SUNDAY, WEEKLY_SUMMARY_HOUR, zone)
        val (thisTotal, lastTotal) = weekTotals(input.expenses, fireAt, zone)
        val content = NotificationRules.weeklySummary(thisTotal, lastTotal, input.formatAmount(thisTotal), text) ?: return null
        return PlannedNotification("weekly-${fireAt.toLocalDateTime(zone).date}", NotificationKind.WEEKLY_SUMMARY, fireAt, content)
    }

    /** This week's (Monday until [at]) and last week's expense totals, as the weekly worker adds them. */
    fun weekTotals(expenses: List<ExpenseAt>, at: Instant, zone: TimeZone): Pair<Double, Double> {
        val date = at.toLocalDateTime(zone).date
        val monday = date.minus(date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val thisStart = monday.atStartOfDayIn(zone).toEpochMilliseconds()
        val lastStart = thisStart - WEEK_MILLIS
        val end = at.toEpochMilliseconds()
        val thisTotal = expenses.filter { it.at.toEpochMilliseconds() in thisStart..end }.sumOf { it.amount }
        val lastTotal = expenses.filter { it.at.toEpochMilliseconds() in lastStart until thisStart }.sumOf { it.amount }
        return thisTotal to lastTotal
    }

    private suspend fun alerts(now: Instant, zone: TimeZone, input: NotificationPlanInput, text: NotificationText, days: Int): List<PlannedNotification> {
        val today = now.toLocalDateTime(zone).date
        return (0 until days).flatMap { offset ->
            val day = today.plus(offset, DateTimeUnit.DAY)
            listOfNotNull(
                NotificationRules.upcoming(input.upcomingOn(day.plus(1, DateTimeUnit.DAY)), text)?.let {
                    PlannedNotification("upcoming-$day", NotificationKind.UPCOMING_RECURRING, at(day, UPCOMING_ALERT_HOUR, 0, zone), it)
                },
                NotificationRules.debtDue(input.debtsDueOn(day), text)?.let {
                    PlannedNotification("debt-$day", NotificationKind.DEBT_DUE, at(day, DEBT_DUE_HOUR, 0, zone), it)
                },
            )
        }.filter { it.at > now }
    }

    /**
     * [hour]:[minute] on [day]; on the night the clocks go forward a time that doesn't exist
     * becomes the first moment after the gap, as `nextTimeOfDay` does.
     */
    private fun at(day: LocalDate, hour: Int, minute: Int, zone: TimeZone): Instant = LocalDateTime(day, LocalTime(hour, minute)).toInstant(zone)

    private const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1000
}
