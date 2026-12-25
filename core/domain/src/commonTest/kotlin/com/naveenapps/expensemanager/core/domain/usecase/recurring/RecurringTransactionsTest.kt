package com.naveenapps.expensemanager.core.domain.usecase.recurring

import com.naveenapps.expensemanager.core.domain.assertContainsExactly
import com.naveenapps.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.CheckTransactionValidationUseCase
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountDeleteImpact
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.FrequentTransaction
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.RecurringTransaction
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.repository.AccountRepository
import com.naveenapps.expensemanager.core.repository.RecurringTransactionRepository
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class RecurringTransactionsTest {

    private val tz = TimeZone.currentSystemDefault()

    /** That wall-clock time in [tz], as the Instant every recurring API takes (KMP groundwork C3). */
    private fun date(y: Int, m: Int, d: Int, h: Int = 9): Instant = LocalDateTime(y, m, d, h, 0).toInstant(tz)

    private fun instant(y: Int, m: Int, d: Int, h: Int = 9) = date(y, m, d, h)

    private fun Instant.local() = toLocalDateTime(tz)

    // region occurrenceDate

    @Test
    fun `monthly on the 31st clamps to short months and goes back to the 31st`() {
        val start = date(2026, 1, 31)
        val days = (1..3).map { occurrenceDate(start, RecurringFrequency.MONTHLY, it).local().date }
        assertEquals(listOf("2026-02-28", "2026-03-31", "2026-04-30"), days.map { it.toString() })
    }

    @Test
    fun `daily weekly and yearly keep the time of day`() {
        val start = date(2026, 10, 3, 18)
        assertEquals(LocalDateTime(2026, 10, 5, 18, 0), occurrenceDate(start, RecurringFrequency.DAILY, 2).local())
        assertEquals(LocalDateTime(2026, 10, 10, 18, 0), occurrenceDate(start, RecurringFrequency.WEEKLY, 1).local())
        assertEquals(LocalDateTime(2027, 10, 3, 18, 0), occurrenceDate(start, RecurringFrequency.YEARLY, 1).local())
    }

    // endregion

    // region processing

    // Every account exists, is active and is in USD, so occurrences pass the normal validation.
    private val accounts = FakeAccountRepository()

    private fun processUseCase(
        rules: RecurringTransactionRepository,
        transactions: TransactionRepository,
    ) = ProcessRecurringTransactionsUseCase(
        rules,
        transactions,
        accounts,
        AddTransactionUseCase(transactions, CheckTransactionValidationUseCase(accounts)),
    )

    private fun rule(start: Instant, frequency: RecurringFrequency = RecurringFrequency.MONTHLY) = RecurringTransaction(
        id = "rule",
        notes = "Rent",
        categoryId = "rent",
        fromAccountId = "bank",
        toAccountId = null,
        type = TransactionType.EXPENSE,
        amount = 1000.0,
        frequency = frequency,
        startDate = start,
        nextOccurrence = 1,
        nextDueDate = occurrenceDate(start, frequency, 1),
        createdOn = start,
        updatedOn = start,
    )

    @Test
    fun `missed occurrences are caught up and the rule moves past now`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 7, 1)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        val created = process(now = date(2026, 10, 3))

        // Aug 1, Sep 1, Oct 1 (Jul 1 was the original transaction).
        assertEquals(3, created)
        assertEquals(listOf("2026-08-01", "2026-09-01", "2026-10-01"), transactions.added.map { it.createdOn.local().date.toString() })
        assertEquals(3, transactions.added.map { it.id }.toSet().size)
        assertTrue(transactions.added.all { it.amount.amount == 1000.0 && it.notes == "Rent" })
        // Occurrences carry their account's currency, as every saved transaction must.
        assertTrue(transactions.added.all { it.fromCurrencyCode == "USD" && it.toCurrencyCode == "USD" })
        val updated = rules.rules.value.single()
        assertEquals(4, updated.nextOccurrence)
        assertEquals("2026-11-01", updated.nextDueDate.local().date.toString())
    }

    @Test
    fun `running again creates nothing new`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 9, 1)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        process(now = date(2026, 10, 3))
        val second = process(now = date(2026, 10, 3))

        assertEquals(0, second)
        assertEquals(1, transactions.added.size)
    }

    @Test
    fun `an interrupted run never logs the same occurrence twice`() = runTest {
        val original = rule(date(2026, 7, 1))
        val rules = FakeRecurringRepository(original)
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        process(now = date(2026, 8, 15))
        // Simulate the process dying after the Aug 1 transaction was saved but before the
        // rule was advanced: the stored rule still points at occurrence 1.
        rules.rules.value = listOf(original)
        val created = process(now = date(2026, 10, 3))

        assertEquals(2, created)
        assertEquals(listOf("2026-08-01", "2026-09-01", "2026-10-01"), transactions.added.map { it.createdOn.local().date.toString() })
        assertEquals(4, rules.rules.value.single().nextOccurrence)
    }

    @Test
    fun `progress is saved after every occurrence`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 7, 1)))
        val transactions = FakeTransactionRepository(failAfter = 1)
        val process = processUseCase(rules, transactions)

        assertEquals(1, process(now = date(2026, 10, 3)))
        // Aug 1 was saved, Sep 1 failed: the rule now points at Sep 1, not back at Aug 1.
        assertEquals(2, rules.rules.value.single().nextOccurrence)
    }

    @Test
    fun `a failed save stops that rule without skipping the occurrence`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 8, 1)))
        val transactions = FakeTransactionRepository(fail = true)
        val process = processUseCase(rules, transactions)

        assertEquals(0, process(now = date(2026, 10, 3)))
        assertEquals(1, rules.rules.value.single().nextOccurrence)
    }

    @Test
    fun `an occurrence is logged from the start of its day - not its time of day`() = runTest {
        // Rent was first added on Sep 1 at 6 pm; on Oct 1 the user opens the app in the morning.
        val rules = FakeRecurringRepository(rule(date(2026, 9, 1, h = 18)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        val created = process(now = date(2026, 10, 1, h = 9))

        assertEquals(1, created)
        // It keeps the rule's time of day.
        assertEquals(LocalDateTime(2026, 10, 1, 18, 0), transactions.added.single().createdOn.local())
        assertEquals("2026-11-01", rules.rules.value.single().nextDueDate.local().date.toString())
    }

    @Test
    fun `nothing is logged the day before it is due`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 9, 1, h = 6)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        val created = process(now = date(2026, 9, 30, h = 23))

        assertEquals(0, created)
        assertEquals(1, rules.rules.value.single().nextOccurrence)
    }

    @Test
    fun `a template edit made while the processor runs is not overwritten`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 9, 1)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)
        // The user saves a new amount after the processor has read the due rules.
        rules.afterGetDue = {
            rules.rules.value = rules.rules.value.map { it.copy(amount = 1500.0, notes = "New rent") }
        }

        process(now = date(2026, 10, 3))

        val stored = rules.rules.value.single()
        assertEquals(1500.0, stored.amount)
        assertEquals("New rent", stored.notes)
        // Oct 1 was still logged and the rule moved on to Nov 1.
        assertEquals(2, stored.nextOccurrence)
    }

    // endregion

    // region editing

    private fun updateUseCase(rules: FakeRecurringRepository, transactions: FakeTransactionRepository = FakeTransactionRepository()) = UpdateRecurringTransactionUseCase(rules, processUseCase(rules, transactions))

    @Test
    fun `a new rule dated in the past fills in the missed months straight away`() = runTest {
        // Rent entered today (Oct 3) with a start date of Jul 1; the Jul 1 transaction itself
        // was just saved by the create screen.
        val rules = FakeRecurringRepository()
        val transactions = FakeTransactionRepository()
        val create = CreateRecurringTransactionUseCase(rules, processUseCase(rules, transactions))
        val first = Transaction(
            id = "first",
            notes = "Rent",
            categoryId = "rent",
            fromAccountId = "bank",
            toAccountId = null,
            type = TransactionType.EXPENSE,
            amount = com.naveenapps.expensemanager.core.model.Amount(1000.0),
            imagePath = "",
            createdOn = instant(2026, 7, 1),
            updatedOn = instant(2026, 7, 1),
            fromCurrencyCode = "USD",
            toCurrencyCode = "USD",
        )

        create(first, RecurringFrequency.MONTHLY, now = date(2026, 10, 3))

        assertEquals(listOf("2026-08-01", "2026-09-01", "2026-10-01"), transactions.added.map { it.createdOn.local().date.toString() })
        assertEquals("2026-11-01", rules.rules.value.single().nextDueDate.local().date.toString())
    }

    // region planned (future start) and upcoming

    private fun rentDated(date: Instant) = Transaction(
        id = "plan",
        notes = "Rent",
        categoryId = "rent",
        fromAccountId = "bank",
        toAccountId = null,
        type = TransactionType.EXPENSE,
        amount = com.naveenapps.expensemanager.core.model.Amount(1000.0),
        imagePath = "",
        createdOn = date,
        updatedOn = date,
        fromCurrencyCode = "USD",
        toCurrencyCode = "USD",
    )

    @Test
    fun `a planned rule logs nothing before its start day and its first entry on that day`() = runTest {
        val rules = FakeRecurringRepository()
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)

        val plan = PlanRecurringTransactionUseCase(rules)
        plan(rentDated(date(2026, 12, 5)), RecurringFrequency.MONTHLY, now = date(2026, 11, 3))

        assertTrue(transactions.added.isEmpty())
        assertEquals(0, process(now = date(2026, 12, 4, h = 23)))

        assertEquals(1, process(now = date(2026, 12, 5, h = 7)))
        assertEquals("2026-12-05", transactions.added.single().createdOn.local().date.toString())
        assertEquals("2027-01-05", rules.rules.value.single().nextDueDate.local().date.toString())

        // Processing again the same day never doubles it.
        assertEquals(0, process(now = date(2026, 12, 5, h = 20)))
    }

    @Test
    fun `only a later calendar day counts as planned`() {
        val now = date(2026, 11, 3, h = 9)
        assertFalse(isOnLaterDay(date(2026, 11, 3, h = 23), now, tz))
        assertFalse(isOnLaterDay(date(2026, 11, 2), now, tz))
        assertTrue(isOnLaterDay(date(2026, 11, 4, h = 0), now, tz))
    }

    @Test
    fun `upcoming totals count every occurrence in the next 30 days - soonest rule first`() {
        val now = date(2026, 11, 3)
        val rent = rule(date(2026, 10, 5)).copy(id = "rent", nextOccurrence = 1, nextDueDate = instant(2026, 11, 5))
        val tea = rule(date(2026, 11, 4), RecurringFrequency.WEEKLY).copy(
            id = "tea",
            amount = 20.0,
            nextOccurrence = 0,
            nextDueDate = instant(2026, 11, 4),
        )
        val salary = rule(date(2026, 11, 30)).copy(
            id = "salary",
            type = TransactionType.INCOME,
            amount = 50_000.0,
            nextOccurrence = 0,
            nextDueDate = instant(2026, 11, 30),
        )
        val transfer = rule(date(2026, 11, 10)).copy(
            id = "savings",
            type = TransactionType.TRANSFER,
            toAccountId = "savings",
            nextOccurrence = 0,
            nextDueDate = instant(2026, 11, 10),
        )
        val yearly = rule(date(2026, 1, 15), RecurringFrequency.YEARLY).copy(
            id = "insurance",
            nextOccurrence = 1,
            nextDueDate = instant(2027, 1, 15),
        )

        val upcoming = summarizeUpcoming(listOf(yearly, salary, transfer, tea, rent), now, tz)

        assertEquals(listOf("tea", "rent", "savings", "salary", "insurance"), upcoming.rules.map { it.id })
        // Rent once (Nov 5) + tea on Nov 4, 11, 18, 25 and Dec 2 (window ends Dec 3).
        assertEquals(1000.0 + 5 * 20.0, upcoming.expenseDue)
        assertEquals(50_000.0, upcoming.incomeDue)
    }

    @Test
    fun `the evening heads-up covers weekly and monthly and yearly entries added tomorrow only`() {
        val tomorrow = kotlinx.datetime.LocalDate(2026, 11, 5)
        val rent = rule(date(2026, 10, 5)).copy(id = "rent", nextDueDate = instant(2026, 11, 5, h = 9))
        val insurance = rule(date(2025, 11, 5), RecurringFrequency.YEARLY).copy(
            id = "insurance",
            nextDueDate = instant(2026, 11, 5, h = 8),
        )
        val tea = rule(date(2026, 11, 5), RecurringFrequency.DAILY)
            .copy(id = "tea", nextDueDate = instant(2026, 11, 5))
        val gym = rule(date(2026, 10, 29, h = 18), RecurringFrequency.WEEKLY)
            .copy(id = "gym", nextDueDate = instant(2026, 11, 5, h = 18))
        val later = rule(date(2026, 10, 6)).copy(id = "later", nextDueDate = instant(2026, 11, 6))
        val overdue = rule(date(2026, 10, 1)).copy(id = "overdue", nextDueDate = instant(2026, 11, 1))

        val due = rulesAddedOn(listOf(rent, insurance, tea, gym, later, overdue), tomorrow, tz)

        // Soonest first; daily, the day after and overdue ones are left out.
        assertEquals(listOf("insurance", "rent", "gym"), due.map { it.id })
    }

    @Test
    fun `an overdue rule not yet logged still counts as due`() {
        val now = date(2026, 11, 3)
        val overdue = rule(date(2026, 10, 1)).copy(nextOccurrence = 1, nextDueDate = instant(2026, 11, 1))

        // Nov 1 (logged on the next app start) and Dec 1, both inside the window.
        assertEquals(2000.0, summarizeUpcoming(listOf(overdue), now, tz).expenseDue)
    }

    // endregion

    @Test
    fun `moving the next date to today logs it straight away`() = runTest {
        val original = rule(date(2026, 9, 1)).copy(nextOccurrence = 1, nextDueDate = instant(2026, 10, 1))
        val rules = FakeRecurringRepository(original)
        val transactions = FakeTransactionRepository()

        updateUseCase(rules, transactions)("rule", changes(original, nextDueDate = date(2026, 10, 3, h = 8)), now = date(2026, 10, 3, h = 9))

        assertContainsExactly(listOf("2026-10-03"), transactions.added.map { it.createdOn.local().date.toString() })
    }

    private fun changes(
        base: RecurringTransaction,
        amount: Double = base.amount,
        notes: String = base.notes,
        frequency: RecurringFrequency = base.frequency,
        nextDueDate: Instant = base.nextDueDate,
    ) = RecurringTransactionChanges(
        amount = amount,
        notes = notes,
        categoryId = base.categoryId,
        fromAccountId = base.fromAccountId,
        toAccountId = base.toAccountId,
        frequency = frequency,
        nextDueDate = nextDueDate,
    )

    @Test
    fun `template edit updates the rule in place and keeps its schedule`() = runTest {
        val original = rule(date(2026, 9, 1)).copy(nextOccurrence = 2, nextDueDate = instant(2026, 11, 1))
        val rules = FakeRecurringRepository(original)

        val result = updateUseCase(rules)(
            "rule",
            changes(original, amount = 1200.0, notes = "Rent + parking"),
            now = date(2026, 10, 3),
        )

        assertIs<Resource.Success<*>>(result)
        val stored = rules.rules.value.single()
        assertEquals("rule", stored.id)
        assertEquals(1200.0, stored.amount)
        assertEquals("Rent + parking", stored.notes)
        assertEquals(2, stored.nextOccurrence)
        assertEquals(original.startDate, stored.startDate)
    }

    @Test
    fun `edited template is used for the next occurrence but past ones are untouched`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 8, 1)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)
        process(now = date(2026, 9, 15)) // logs Sep 1 at 1000

        updateUseCase(rules, transactions)(
            "rule",
            changes(rules.rules.value.single(), amount = 1200.0),
            now = date(2026, 9, 15),
        )
        process(now = date(2026, 10, 3)) // logs Oct 1 at the new amount

        assertEquals(listOf(1000.0, 1200.0), transactions.added.map { it.amount.amount })
    }

    @Test
    fun `schedule change starts a new series that never reuses an occurrence id`() = runTest {
        val rules = FakeRecurringRepository(rule(date(2026, 8, 1)))
        val transactions = FakeTransactionRepository()
        val process = processUseCase(rules, transactions)
        process(now = date(2026, 9, 15)) // logs Sep 1 as occurrence 1

        val result = updateUseCase(rules, transactions)(
            "rule",
            changes(rules.rules.value.single(), frequency = RecurringFrequency.WEEKLY, nextDueDate = date(2026, 9, 20)),
            now = date(2026, 9, 15),
        )
        process(now = date(2026, 10, 1))

        val newRule = (result as Resource.Success).data
        assertNotEquals("rule", newRule.id)
        assertContainsExactly(listOf(newRule.id), rules.rules.value.map { it.id })
        // Sep 1 (old series), then Sep 20 and Sep 27 from the new weekly series.
        assertEquals(listOf("2026-09-01", "2026-09-20", "2026-09-27"), transactions.added.map { it.createdOn.local().date.toString() })
        assertEquals(3, transactions.added.map { it.id }.toSet().size)
    }

    @Test
    fun `schedule change to a past date is rejected and nothing changes`() = runTest {
        val original = rule(date(2026, 9, 1))
        val rules = FakeRecurringRepository(original)

        val result = updateUseCase(rules)(
            "rule",
            changes(original, nextDueDate = date(2026, 9, 10)),
            now = date(2026, 10, 3),
        )

        assertIs<Resource.Error>(result)
        assertEquals(original, rules.rules.value.single())
    }

    @Test
    fun `editing a deleted rule fails`() = runTest {
        val rules = FakeRecurringRepository()

        val result = updateUseCase(rules)("gone", changes(rule(date(2026, 9, 1))))

        assertIs<Resource.Error>(result)
    }

    @Test
    fun `rule id is recovered from an occurrence id`() {
        val ruleId = "3f2a9c1e-7b4d-4e8a-9a51-0c6d2b7e8f10"
        val occurrenceId = ProcessRecurringTransactionsUseCase.occurrenceTransactionId(ruleId, 12)

        assertEquals(ruleId, ProcessRecurringTransactionsUseCase.ruleIdFromOccurrenceId(occurrenceId))
        assertNull(ProcessRecurringTransactionsUseCase.ruleIdFromOccurrenceId("plain-transaction-id"))
        assertNull(ProcessRecurringTransactionsUseCase.ruleIdFromOccurrenceId("recurring-abc-notanumber"))
    }

    // endregion

    private class FakeRecurringRepository(vararg initial: RecurringTransaction) : RecurringTransactionRepository {
        val rules = MutableStateFlow(initial.toList())

        /** Runs right after getDue returns, to simulate something changing mid-run. */
        var afterGetDue: (() -> Unit)? = null

        override fun getAll(): Flow<List<RecurringTransaction>> = rules
        override suspend fun getDue(dueBefore: Instant) = rules.value.filter { it.nextDueDate <= dueBefore }
            .also { afterGetDue?.invoke() }
        override suspend fun findById(id: String) = rules.value.firstOrNull { it.id == id }
        override suspend fun advance(id: String, nextOccurrence: Int, nextDueDate: Instant, updatedOn: Instant) {
            rules.value = rules.value.map {
                if (it.id == id) it.copy(nextOccurrence = nextOccurrence, nextDueDate = nextDueDate, updatedOn = updatedOn) else it
            }
        }
        override suspend fun replace(oldId: String, replacement: RecurringTransaction) {
            rules.value = rules.value.filterNot { it.id == oldId } + replacement
        }
        override suspend fun add(recurring: RecurringTransaction) {
            rules.value = rules.value + recurring
        }
        override suspend fun update(recurring: RecurringTransaction) {
            rules.value = rules.value.map { if (it.id == recurring.id) recurring else it }
        }
        override suspend fun delete(id: String) {
            rules.value = rules.value.filterNot { it.id == id }
        }
    }

    /** Every id is an active USD account. */
    private class FakeAccountRepository : AccountRepository {
        override fun getAccounts(): Flow<List<Account>> = error("unused")
        override suspend fun findAccount(accountId: String): Resource<Account> = Resource.Success(
            Account(
                id = accountId,
                name = accountId,
                type = AccountType.REGULAR,
                storedIcon = StoredIcon(name = "savings", backgroundColor = "#FFFFFF"),
                createdOn = Instant.fromEpochMilliseconds(0),
                updatedOn = Instant.fromEpochMilliseconds(0),
                currencyCode = "USD",
            ),
        )
        override suspend fun addAccount(account: Account): Resource<Boolean> = error("unused")
        override suspend fun updateAccount(account: Account): Resource<Boolean> = error("unused")
        override suspend fun updateAllAccount(accounts: List<Account>): Resource<Boolean> = error("unused")
        override suspend fun setAccountArchived(accountId: String, archived: Boolean): Resource<Boolean> = error("unused")
        override suspend fun hasTransactions(accountId: String): Boolean = error("unused")
        override suspend fun deleteAccount(account: Account): Resource<Boolean> = error("unused")
        override suspend fun getAccountDeleteImpact(accountId: String): Resource<AccountDeleteImpact> = error("unused")
    }

    private class FakeTransactionRepository(
        private val fail: Boolean = false,
        private val failAfter: Int = Int.MAX_VALUE,
    ) : TransactionRepository {
        val added = mutableListOf<Transaction>()
        override suspend fun addTransaction(transaction: Transaction): Resource<Boolean> {
            if (fail || added.size >= failAfter) return Resource.Error(Exception("fail"))
            added += transaction
            return Resource.Success(true)
        }
        override suspend fun findTransactionById(transactionId: String): Resource<Transaction> = added.firstOrNull { it.id == transactionId }?.let { Resource.Success(it) }
            ?: Resource.Error(NoSuchElementException(transactionId))
        override suspend fun updateTransaction(transaction: Transaction): Resource<Boolean> = error("unused")
        override suspend fun deleteTransaction(transaction: Transaction): Resource<Boolean> = error("unused")
        override fun getAllTransaction(): Flow<List<Transaction>?> = flowOf(added)
        override fun getAllFilteredTransaction(
            accounts: List<String>,
            categories: List<String>,
            transactionType: List<Int>,
        ): Flow<List<Transaction>?> = flowOf(added)
        override fun getFilteredTransaction(
            accounts: List<String>,
            categories: List<String>,
            transactionType: List<Int>,
            startDate: Long,
            endDate: Long,
        ): Flow<List<Transaction>?> = flowOf(added)
        override fun getFrequentTransactions(
            transactionTypes: List<TransactionType>,
            since: Long,
            minCount: Int,
            limit: Int,
        ): Flow<List<FrequentTransaction>> = flowOf(emptyList())
        override suspend fun findCategoryIdsByNotes(type: TransactionType, notes: String, limit: Int): List<String> = emptyList()
        override suspend fun findLatestAccountIdByNotes(type: TransactionType, notes: String): String? = null
    }
}
