package com.naveenapps.expensemanager.feature.debt.list

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.feature.debt.DebtStatus
import org.junit.Test

class DebtFilterTest {

    private val ravi = row("ravi", "Ravi Kumar", DebtStatus.OWES_YOU)
    private val priya = row("priya", "Priya", DebtStatus.YOU_OWE)
    private val arun = row("arun", "Arun", DebtStatus.SETTLED)
    private val people = listOf(ravi, priya, arun)

    @Test
    fun `all with no search shows everyone`() {
        assertThat(people.filterPeople(DebtFilter.ALL, "")).isEqualTo(people)
    }

    @Test
    fun `owes you shows only people who owe the user`() {
        assertThat(people.filterPeople(DebtFilter.OWES_YOU, "")).containsExactly(ravi)
    }

    @Test
    fun `you owe shows only people the user owes`() {
        assertThat(people.filterPeople(DebtFilter.YOU_OWE, "")).containsExactly(priya)
    }

    @Test
    fun `search matches part of the name ignoring case and spaces around it`() {
        assertThat(people.filterPeople(DebtFilter.ALL, "  kum ")).containsExactly(ravi)
    }

    @Test
    fun `search and filter apply together`() {
        assertThat(people.filterPeople(DebtFilter.YOU_OWE, "ravi")).isEmpty()
    }

    private fun row(id: String, name: String, status: DebtStatus) = DebtPersonRow(
        id = id,
        name = name,
        status = status,
        amount = "",
        dueDate = null,
        isOverdue = false,
    )
}
