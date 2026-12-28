package com.naveenapps.expensemanager.demo

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.appshell.demo.DemoAccountId
import com.naveenapps.expensemanager.appshell.demo.DemoCurrency
import com.naveenapps.expensemanager.appshell.demo.DemoDataGenerator
import com.naveenapps.expensemanager.appshell.demo.DemoPerson
import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.junit.Test

class DemoDataGeneratorTest {

    private val zone = TimeZone.currentSystemDefault()

    /** [month] is 1-based (10 = October). */
    private fun date(year: Int, month: Int, day: Int, hour: Int = 12): Instant = LocalDateTime(year, month, day, hour, 0).toInstant(zone)

    @Test
    fun `nothing is dated in the future`() {
        val today = date(2026, 10, 14, hour = 10)
        val plan = DemoDataGenerator.generate(today = today, months = 3)
        assertThat(plan.transactions.maxOf { it.date }).isAtMost(today)
    }

    @Test
    fun `covers the requested months and is sorted`() {
        val today = date(2026, 10, 20)
        val plan = DemoDataGenerator.generate(today = today, months = 3)
        val months = plan.transactions.map { it.date.toLocalDateTime(zone).month.number }.toSet()
        assertThat(months).containsExactly(8, 9, 10)
        assertThat(plan.transactions.map { it.date }).isInOrder()
        assertThat(plan.budgets).hasSize(9)
    }

    @Test
    fun `same input gives the same data`() {
        val today = date(2026, 10, 20)
        assertThat(DemoDataGenerator.generate(today)).isEqualTo(DemoDataGenerator.generate(today))
    }

    @Test
    fun `bank and cash never go negative`() {
        listOf(1, 9, 20, 28).forEach { day ->
            val plan = DemoDataGenerator.generate(today = date(2026, 10, day), months = 3)
            val balance = plan.accounts.associate { it.id to it.openingUsd }.toMutableMap()
            plan.transactions.forEach { t ->
                when (t.type) {
                    TransactionType.INCOME -> balance[t.fromAccountId] = balance.getValue(t.fromAccountId) + t.amountUsd

                    TransactionType.EXPENSE -> balance[t.fromAccountId] = balance.getValue(t.fromAccountId) - t.amountUsd

                    TransactionType.TRANSFER -> {
                        balance[t.fromAccountId] = balance.getValue(t.fromAccountId) - t.amountUsd
                        balance[t.toAccountId!!] = balance.getValue(t.toAccountId!!) + t.amountUsd
                    }
                }
                assertThat(balance.getValue(DemoAccountId.BANK)).isAtLeast(0.0)
                assertThat(balance.getValue(DemoAccountId.CASH)).isAtLeast(0.0)
                assertThat(balance.getValue(DemoAccountId.CARD)).isAtLeast(-3_000.0)
            }
        }
    }

    @Test
    fun `each repeating item becomes exactly one recurring rule`() {
        val plan = DemoDataGenerator.generate(today = date(2026, 10, 20), months = 3)
        // salary, internet, streaming, gym
        assertThat(plan.transactions.count { it.repeat != null }).isEqualTo(4)
    }

    @Test
    fun `lent and borrowed cover every kind and leave the intended balances`() {
        val plan = DemoDataGenerator.generate(today = date(2026, 10, 20), months = 3)
        assertThat(plan.debts.map { it.kind }.toSet()).containsExactlyElementsIn(DebtEntryKind.entries)
        assertThat(plan.debts.map { it.date }).isInOrder()
        assertThat(plan.debts.maxOf { it.date }).isAtMost(date(2026, 10, 20))

        // Positive: they owe the user.
        val balances = plan.debts.groupBy { it.person }
            .mapValues { (_, entries) -> entries.sumOf { it.kind.balanceSign * it.amountUsd } }
        assertThat(balances).containsExactly(
            DemoPerson.PART_PAID, 70.0,
            DemoPerson.OVERDUE, 60.0,
            DemoPerson.I_OWE, -120.0,
            DemoPerson.DUE_TODAY, -45.0,
            DemoPerson.SETTLED, 0.0,
        )
    }

    @Test
    fun `the current month is full even early on`() {
        mapOf(1 to 10, 5 to 20).forEach { (day, atLeast) ->
            val today = date(2026, 12, day)
            val plan = DemoDataGenerator.generate(today = today, months = 3)
            val thisMonth = plan.transactions.count { it.date.toLocalDateTime(zone).month.number == 12 }
            assertThat(thisMonth).isAtLeast(atLeast)
        }
    }

    @Test
    fun `lent and borrowed are dated in the current month`() {
        listOf(2, 5, 28).forEach { day ->
            val plan = DemoDataGenerator.generate(today = date(2026, 12, day), months = 3)
            assertThat(plan.debts.map { it.date.toLocalDateTime(zone).month.number }.toSet()).containsExactly(12)
            // Nothing is due before it was lent or borrowed.
            plan.debts.filter { it.dueDate != null }.forEach {
                assertThat(it.date.toLocalDateTime(zone).date).isAtMost(it.dueDate!!.toLocalDateTime(zone).date)
            }
        }
    }

    @Test
    fun `planned entries start later and use every frequency`() {
        val today = date(2026, 10, 20, hour = 23)
        val plan = DemoDataGenerator.generate(today = today, months = 3)
        assertThat(plan.planned.map { it.frequency }.toSet()).containsExactlyElementsIn(RecurringFrequency.entries)
        plan.planned.forEach { assertThat(it.firstDate).isAtLeast(date(2026, 10, 21, hour = 0)) }
        assertThat(plan.planned.count { it.type == TransactionType.TRANSFER }).isEqualTo(1)
    }

    @Test
    fun `lending doesn't push bank or cash below zero`() {
        listOf(1, 9, 20, 28).forEach { day ->
            val plan = DemoDataGenerator.generate(today = date(2026, 10, day), months = 1)
            val lentOut = plan.debts.filter { it.accountId == DemoAccountId.CASH }
                .sumOf { it.kind.accountSign * it.amountUsd }
            assertThat(lentOut).isAtLeast(0.0)
            val bankOpening = plan.accounts.first { it.id == DemoAccountId.BANK }.openingUsd
            var bank = bankOpening
            plan.debts.filter { it.accountId == DemoAccountId.BANK }.forEach {
                bank += it.kind.accountSign * it.amountUsd
                assertThat(bank).isAtLeast(0.0)
            }
        }
    }

    @Test
    fun `currency amounts are rounded to sensible steps`() {
        assertThat(DemoCurrency.convert(54.37, "USD", 2)).isEqualTo(54.37)
        assertThat(DemoCurrency.convert(54.37, "JPY", 0)).isEqualTo(8_160.0)
        assertThat(DemoCurrency.convert(54.37, "INR", 2)).isEqualTo(4_570.0)
        assertThat(DemoCurrency.convert(54.37, "IDR", 0)).isEqualTo(870_000.0)
        assertThat(DemoCurrency.convert(54.37, "XYZ", 2)).isEqualTo(54.37)
    }
}
