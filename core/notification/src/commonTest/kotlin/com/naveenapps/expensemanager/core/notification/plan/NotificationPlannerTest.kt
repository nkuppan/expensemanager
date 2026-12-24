package com.naveenapps.expensemanager.core.notification.plan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class NotificationPlannerTest {
    private val zone = TimeZone.of("Europe/London")
    private val text = FakeNotificationText

    private fun at(text: String): Instant = LocalDateTime.parse(text).toInstant(zone)

    private fun input(
        reminderOn: Boolean = true,
        lastActiveDay: LocalDate? = null,
        upcomingOn: suspend (LocalDate) -> List<UpcomingEntry> = { emptyList() },
        debtsDueOn: suspend (LocalDate) -> List<DueDebt> = { emptyList() },
        expenses: List<ExpenseAt> = emptyList(),
    ) = NotificationPlanInput(
        reminderOn = reminderOn,
        reminderHour = 21,
        reminderMinute = 0,
        lastActiveDay = lastActiveDay,
        upcomingAlertsOn = true,
        upcomingOn = upcomingOn,
        debtsDueOn = debtsDueOn,
        expenses = expenses,
        formatAmount = { it.toInt().toString() },
    )

    private fun List<PlannedNotification>.of(kind: NotificationKind) = filter { it.kind == kind }

    @Test
    fun sevenRemindersFromTheNextReminderTime() = runTest {
        val plan = NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(), text).of(NotificationKind.DAILY_REMINDER)
        assertEquals(7, plan.size)
        assertEquals(at("2026-12-24T21:00"), plan.first().at)
        assertEquals("reminder-2026-12-24", plan.first().id)
        assertEquals(at("2026-12-30T21:00"), plan.last().at)
    }

    @Test
    fun todaysReminderIsSkippedOnceSomethingIsLogged() = runTest {
        val plan = NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(lastActiveDay = LocalDate(2026, 12, 24)), text)
            .of(NotificationKind.DAILY_REMINDER)
        assertEquals(6, plan.size)
        assertEquals(at("2026-12-25T21:00"), plan.first().at)
    }

    @Test
    fun afterTheReminderTimeTheFirstOneIsTomorrow() = runTest {
        val plan = NotificationPlanner.plan(at("2026-12-24T22:00"), zone, input(), text).of(NotificationKind.DAILY_REMINDER)
        assertEquals(at("2026-12-25T21:00"), plan.first().at)
    }

    @Test
    fun noRemindersWhenSwitchedOff() = runTest {
        assertTrue(NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(reminderOn = false), text).of(NotificationKind.DAILY_REMINDER).isEmpty())
    }

    @Test
    fun remindersKeepTheirLocalTimeAcrossTheClockChange() = runTest {
        // UK clocks go forward on 29 March 2026 at 01:00.
        val plan = NotificationPlanner.plan(at("2026-03-27T10:00"), zone, input(), text).of(NotificationKind.DAILY_REMINDER)
        plan.forEach { assertEquals(21, it.at.toLocalDateTime(zone).hour) }
    }

    @Test
    fun upcomingIsTheEveningBeforeAndDebtsTheMorningOf() = runTest {
        val rentDay = LocalDate(2026, 12, 28)
        val plan = NotificationPlanner.plan(
            at("2026-12-24T10:00"),
            zone,
            input(
                upcomingOn = { if (it == rentDay) listOf(UpcomingEntry("Rent", "100")) else emptyList() },
                debtsDueOn = { if (it == rentDay) listOf(DueDebt("Ravi", "5", true)) else emptyList() },
            ),
            text,
        )
        assertEquals(listOf(at("2026-12-27T19:00")), plan.of(NotificationKind.UPCOMING_RECURRING).map { it.at })
        assertEquals("Tomorrow: Rent", plan.of(NotificationKind.UPCOMING_RECURRING).single().content.title)
        assertEquals(listOf(at("2026-12-28T10:00")), plan.of(NotificationKind.DEBT_DUE).map { it.at })
    }

    @Test
    fun alertsThatAlreadyPassedTodayAreLeftOut() = runTest {
        val today = LocalDate(2026, 12, 24)
        val plan = NotificationPlanner.plan(at("2026-12-24T12:00"), zone, input(debtsDueOn = { if (it == today) listOf(DueDebt("Ravi", "5", true)) else emptyList() }), text)
        assertTrue(plan.of(NotificationKind.DEBT_DUE).isEmpty())
    }

    @Test
    fun weeklySummaryOnSundayEveningWithTheWeeksTotals() = runTest {
        val expenses = listOf(
            ExpenseAt(at("2026-12-15T09:00"), 100.0), // last week (Mon 14 – Sun 20)
            ExpenseAt(at("2026-12-21T09:00"), 50.0), // this week (Mon 21 – Sun 27)
            ExpenseAt(at("2026-12-23T09:00"), 25.0),
        )
        val weekly = NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(expenses = expenses), text)
            .of(NotificationKind.WEEKLY_SUMMARY).single()
        assertEquals(at("2026-12-27T19:00"), weekly.at)
        assertEquals(listOf(text.weeklySummaryLess("75", 25)), weekly.content.lines)
    }

    @Test
    fun noWeeklySummaryWithoutExpenses() = runTest {
        assertTrue(NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(), text).of(NotificationKind.WEEKLY_SUMMARY).isEmpty())
    }

    @Test
    fun theWholePlanStaysUnderIosLimit() = runTest {
        val every = input(
            upcomingOn = { listOf(UpcomingEntry("Rent", "1")) },
            debtsDueOn = { listOf(DueDebt("Ravi", "1", true)) },
            expenses = listOf(ExpenseAt(at("2026-12-23T09:00"), 10.0)),
        )
        val plan = NotificationPlanner.plan(at("2026-12-24T08:00"), zone, every, text)
        assertTrue(plan.size <= NotificationPlanner.IOS_PENDING_LIMIT)
        assertEquals(NotificationPlanner.MAX_ALERTS, plan.count { it.kind == NotificationKind.UPCOMING_RECURRING || it.kind == NotificationKind.DEBT_DUE })
        assertEquals(7, plan.of(NotificationKind.DAILY_REMINDER).size)
        assertEquals(1, plan.of(NotificationKind.WEEKLY_SUMMARY).size)
        assertEquals(plan.map { it.id }.distinct(), plan.map { it.id })
    }

    @Test
    fun planningAgainGivesTheSameIds() = runTest {
        val first = NotificationPlanner.plan(at("2026-12-24T10:00"), zone, input(), text).map { it.id }
        val again = NotificationPlanner.plan(at("2026-12-24T11:00"), zone, input(), text).map { it.id }
        assertEquals(first, again)
    }
}
