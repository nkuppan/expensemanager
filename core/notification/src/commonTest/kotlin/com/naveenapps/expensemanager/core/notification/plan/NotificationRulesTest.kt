package com.naveenapps.expensemanager.core.notification.plan

import com.naveenapps.expensemanager.core.model.BudgetTitle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class NotificationRulesTest {
    private val text = FakeNotificationText

    @Test
    fun weeklySummaryIsQuietWithoutExpenses() = runTest {
        assertNull(NotificationRules.weeklySummary(0.0, 0.0, "0", text))
    }

    @Test
    fun weeklySummaryComparesWithLastWeek() = runTest {
        assertEquals(listOf(text.weeklySummaryFirst("50")), NotificationRules.weeklySummary(50.0, 0.0, "50", text)?.lines)
        assertEquals(listOf(text.weeklySummarySame("104")), NotificationRules.weeklySummary(104.0, 100.0, "104", text)?.lines)
        assertEquals(listOf(text.weeklySummaryLess("75", 25)), NotificationRules.weeklySummary(75.0, 100.0, "75", text)?.lines)
        assertEquals(listOf(text.weeklySummaryMore("150", 50)), NotificationRules.weeklySummary(150.0, 100.0, "150", text)?.lines)
        assertEquals(text.weeklySummaryTitle(), NotificationRules.weeklySummary(150.0, 100.0, "150", text)?.title)
    }

    @Test
    fun upcomingShowsOneOrAList() = runTest {
        assertNull(NotificationRules.upcoming(emptyList(), text))
        val one = NotificationRules.upcoming(listOf(UpcomingEntry("Rent", "₹15,000")), text)
        assertEquals(NotificationContent("Tomorrow: Rent", listOf("₹15,000 will be added automatically.")), one)
        val many = NotificationRules.upcoming(listOf(UpcomingEntry("Rent", "₹15,000"), UpcomingEntry("Salary", "+₹50,000")), text)
        assertEquals(
            NotificationContent("2 recurring entries tomorrow", listOf("Rent · ₹15,000", "Salary · +₹50,000"), "They'll be added automatically."),
            many,
        )
    }

    @Test
    fun debtDueSaysWhoOwesWhom() = runTest {
        assertNull(NotificationRules.debtDue(emptyList(), text))
        assertEquals(
            NotificationContent("Due today: Ravi", listOf("Ravi owes you ₹1,500")),
            NotificationRules.debtDue(listOf(DueDebt("Ravi", "₹1,500", owesUser = true)), text),
        )
        assertEquals(
            NotificationContent("2 debts due today", listOf("Ravi owes you ₹1,500", "You owe Asha ₹200")),
            NotificationRules.debtDue(listOf(DueDebt("Ravi", "₹1,500", true), DueDebt("Asha", "₹200", false)), text),
        )
    }

    @Test
    fun budgetThresholds() = runTest {
        assertNull(NotificationRules.budgetThreshold(79.9f))
        assertEquals(80, NotificationRules.budgetThreshold(80f))
        assertEquals(100, NotificationRules.budgetThreshold(130f))
        assertEquals("b1:12/2026:80", NotificationRules.budgetAlertKey("b1", "12/2026", 80))
        assertEquals("Food is over budget", NotificationRules.budgetAlert(BudgetTitle.Custom("Food"), 100, "1", "2", text).title)
        assertEquals("Food is at 80%", NotificationRules.budgetAlert(BudgetTitle.Custom("Food"), 80, "1", "2", text).title)
    }

    @Test
    fun budgetAlertsUseTheBudgetsNameNotItsData() = runTest {
        // 1.4.40 showed "ThisMonth is at 80%": the title is data and needs its text.
        assertEquals("This month's budget is at 80%", NotificationRules.budgetAlert(BudgetTitle.ThisMonth, 80, "1", "2", text).title)
        assertEquals("This year's budget is over budget", NotificationRules.budgetAlert(BudgetTitle.ThisYear, 100, "1", "2", text).title)
    }
}
