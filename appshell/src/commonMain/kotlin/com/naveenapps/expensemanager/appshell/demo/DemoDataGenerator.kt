package com.naveenapps.expensemanager.appshell.demo

import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * DEBUG BUILDS ONLY — realistic, repeatable sample data for Play Store screenshots and testing.
 *
 * Pure Kotlin (no Android, no database) so it can be unit tested. Amounts are in US dollars;
 * [DemoCurrency] converts them to "nice" amounts in the currency being shown.
 * Category ids match BASE_CATEGORY_LIST (core:domain, DefaultData.kt).
 */
object DemoCategory {
    const val CLOTHING = "1"
    const val ENTERTAINMENT = "2"
    const val FOOD = "3"
    const val HEALTH = "4"
    const val LEISURE = "5"
    const val SHOPPING = "6"
    const val TRANSPORTATION = "7"
    const val UTILITIES = "8"
    const val SALARY = "9"
    const val GIFT = "10"
    const val COUPONS = "11"
}

object DemoAccountId {
    const val BANK = "demo-bank"
    const val CARD = "demo-card"
    const val CASH = "demo-cash"
}

enum class DemoAccountKind { BANK, CARD, CASH }

data class DemoAccount(
    val id: String,
    val kind: DemoAccountKind,
    val type: AccountType,
    val iconName: String,
    val color: String,
    val openingUsd: Double,
    val creditLimitUsd: Double = 0.0,
)

data class DemoTransaction(
    val type: TransactionType,
    val categoryId: String,
    val fromAccountId: String,
    val toAccountId: String?,
    val amountUsd: Double,
    val date: Instant,
    /** Set on the latest occurrence of a repeating bill/income, which becomes a recurring rule. */
    val repeat: RecurringFrequency? = null,
)

data class DemoBudget(
    val month: Instant,
    val amountUsd: Double,
    /** Empty = all categories. */
    val categoryIds: List<String>,
)

/** Who the sample lending and borrowing is with; [DemoDebtNames] gives each a name. */
enum class DemoPerson { PART_PAID, OVERDUE, I_OWE, DUE_TODAY, SETTLED }

data class DemoDebtEntry(
    val person: DemoPerson,
    val kind: DebtEntryKind,
    val amountUsd: Double,
    /** Null = money that didn't touch an account. */
    val accountId: String?,
    val date: Instant,
    val dueDate: Instant? = null,
)

/** What a planned entry is for, shown as its note; see [DemoPlannedNotes]. */
enum class DemoNote { RENT, BUS, MILK, CASH_WITHDRAWAL, INSURANCE }

/** A repeating entry that starts on a later day: only its rule exists, nothing is logged yet. */
data class DemoPlanned(
    val note: DemoNote,
    val type: TransactionType,
    val categoryId: String,
    val fromAccountId: String,
    val toAccountId: String?,
    val amountUsd: Double,
    val frequency: RecurringFrequency,
    val firstDate: Instant,
)

data class DemoPlan(
    val accounts: List<DemoAccount>,
    /** Oldest first, so account balances are applied in order. */
    val transactions: List<DemoTransaction>,
    val budgets: List<DemoBudget>,
    /** Lent, borrowed and paid back, oldest first. */
    val debts: List<DemoDebtEntry>,
    val planned: List<DemoPlanned>,
)

object DemoDataGenerator {

    val ACCOUNTS = listOf(
        DemoAccount(DemoAccountId.BANK, DemoAccountKind.BANK, AccountType.REGULAR, "account_balance", "#1E88E5", openingUsd = 3_150.0),
        DemoAccount(DemoAccountId.CARD, DemoAccountKind.CARD, AccountType.CREDIT, "credit_card", "#8E24AA", openingUsd = 0.0, creditLimitUsd = 3_000.0),
        DemoAccount(DemoAccountId.CASH, DemoAccountKind.CASH, AccountType.REGULAR, "savings", "#43A047", openingUsd = 260.0),
    )

    /**
     * @param today the last day that may get transactions (nothing is dated in the future).
     * @param months how many calendar months to fill, ending with the current one.
     */
    fun generate(
        today: Instant = Clock.System.now(),
        months: Int = 3,
        seed: Int = 42,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): DemoPlan {
        val todayDate = today.toLocalDateTime(zone).date
        val transactions = mutableListOf<DemoTransaction>()
        val budgets = mutableListOf<DemoBudget>()

        for (offset in (months - 1) downTo 0) {
            val monthStart = LocalDate(todayDate.year, todayDate.month, 1).minus(offset, DateTimeUnit.MONTH)
            val daysInMonth = monthStart.daysUntil(monthStart.plus(1, DateTimeUnit.MONTH))
            val isCurrentMonth = offset == 0
            val lastDay = if (isCurrentMonth) todayDate.day else daysInMonth
            val random = Random(seed * 31 + offset)
            transactions += month(monthStart, daysInMonth, lastDay, isCurrentMonth, offset, random, today, zone)
            val monthStartAt = monthStart.atStartOfDayIn(zone)

            budgets += DemoBudget(monthStartAt, amountUsd = 1_800.0, categoryIds = emptyList())
            budgets += DemoBudget(monthStartAt, amountUsd = 650.0, categoryIds = listOf(DemoCategory.FOOD))
            budgets += DemoBudget(
                monthStartAt,
                amountUsd = 200.0,
                categoryIds = listOf(DemoCategory.ENTERTAINMENT, DemoCategory.LEISURE),
            )
        }

        transactions.sortBy { it.date }
        return DemoPlan(
            accounts = ACCOUNTS,
            transactions = markLatestRepeats(transactions),
            budgets = budgets,
            debts = debts(today, zone),
            planned = planned(todayDate, zone),
        )
    }

    private fun dayAt(today: LocalDate, daysFromToday: Int, hour: Int, zone: TimeZone): Instant = LocalDateTime(today.plus(daysFromToday, DateTimeUnit.DAY), LocalTime(hour, 0)).toInstant(zone)

    /**
     * One person for each state the People screens can show: part paid and due soon, overdue,
     * money the user owes (part paid), due today, and settled.
     *
     * Entries are dated in the current month, spread from the 1st to today. Due dates are relative
     * to today. Only the overdue loan can fall in the month before, when today is the 1st.
     */
    private fun debts(now: Instant, zone: TimeZone): List<DemoDebtEntry> {
        val today = now.toLocalDateTime(zone).date
        val firstOfMonth = LocalDate(today.year, today.month, 1)
        val daysSoFar = firstOfMonth.daysUntil(today)

        /** [at]: 0 = the 1st, 1 = today. [order] keeps a repayment after its loan on the same day. */
        fun dateAt(at: Double, order: Int): Instant {
            val date = firstOfMonth.plus((daysSoFar * at).toInt(), DateTimeUnit.DAY)
            val hour = if (date == today) 0 else 11
            return LocalDateTime(date, LocalTime(hour, order)).toInstant(zone)
        }

        fun entry(
            person: DemoPerson,
            kind: DebtEntryKind,
            usd: Double,
            account: String?,
            date: Instant,
            dueIn: Int? = null,
        ) = DemoDebtEntry(
            person = person,
            kind = kind,
            amountUsd = usd,
            accountId = account,
            date = date,
            dueDate = dueIn?.let { dayAt(today, it, 9, zone) },
        )

        val bank = DemoAccountId.BANK
        val cash = DemoAccountId.CASH
        val overdueBy = daysSoFar.coerceIn(1, 3)
        // A loan can't be made after its own due date, which on the 1st is already last month.
        val overdueLent = if (daysSoFar == 0) dayAt(today, -2, 11, zone) else dateAt(0.0, 2)
        return listOf(
            entry(DemoPerson.SETTLED, DebtEntryKind.LENT, 90.0, bank, dateAt(0.0, 0)),
            entry(DemoPerson.I_OWE, DebtEntryKind.BORROWED, 200.0, bank, dateAt(0.0, 1), dueIn = 12),
            entry(DemoPerson.OVERDUE, DebtEntryKind.LENT, 60.0, bank, overdueLent, dueIn = -overdueBy),
            entry(DemoPerson.PART_PAID, DebtEntryKind.LENT, 120.0, bank, dateAt(0.25, 3), dueIn = 5),
            entry(DemoPerson.DUE_TODAY, DebtEntryKind.BORROWED, 45.0, null, dateAt(0.5, 4), dueIn = 0),
            entry(DemoPerson.SETTLED, DebtEntryKind.RECEIVED, 90.0, bank, dateAt(0.5, 5)),
            entry(DemoPerson.I_OWE, DebtEntryKind.PAID, 80.0, bank, dateAt(0.75, 6)),
            entry(DemoPerson.PART_PAID, DebtEntryKind.RECEIVED, 50.0, cash, dateAt(1.0, 7)),
        ).sortedBy { it.date }
    }

    /**
     * Upcoming entries in every frequency, an expense and a transfer, so Home's Upcoming card,
     * the recurring list and the evening heads-up all have something to show.
     */
    private fun planned(today: LocalDate, zone: TimeZone): List<DemoPlanned> {
        fun plan(
            note: DemoNote,
            category: String,
            from: String,
            usd: Double,
            frequency: RecurringFrequency,
            inDays: Int,
            hour: Int = 9,
            to: String? = null,
        ) = DemoPlanned(
            note = note,
            type = if (to == null) TransactionType.EXPENSE else TransactionType.TRANSFER,
            categoryId = category,
            fromAccountId = from,
            toAccountId = to,
            amountUsd = usd,
            frequency = frequency,
            firstDate = dayAt(today, inDays, hour, zone),
        )

        val bank = DemoAccountId.BANK
        val cash = DemoAccountId.CASH
        return listOf(
            plan(DemoNote.RENT, DemoCategory.UTILITIES, bank, 750.0, RecurringFrequency.MONTHLY, inDays = 1),
            plan(DemoNote.BUS, DemoCategory.TRANSPORTATION, cash, 2.5, RecurringFrequency.DAILY, inDays = 1, hour = 18),
            plan(DemoNote.MILK, DemoCategory.FOOD, cash, 8.0, RecurringFrequency.WEEKLY, inDays = 3),
            plan(DemoNote.CASH_WITHDRAWAL, DemoCategory.UTILITIES, bank, 100.0, RecurringFrequency.MONTHLY, inDays = 6, to = cash),
            plan(DemoNote.INSURANCE, DemoCategory.HEALTH, bank, 240.0, RecurringFrequency.YEARLY, inDays = 20),
        )
    }

    private fun month(
        monthStart: LocalDate,
        daysInMonth: Int,
        lastDay: Int,
        isCurrentMonth: Boolean,
        monthsAgo: Int,
        random: Random,
        today: Instant,
        zone: TimeZone,
    ): List<DemoTransaction> {
        val out = mutableListOf<DemoTransaction>()

        fun at(day: Int, hour: Int = random.nextInt(8, 21)): Instant? {
            if (day > lastDay) return null
            val minute = random.nextInt(0, 60)
            val at = LocalDateTime(LocalDate(monthStart.year, monthStart.month, day), LocalTime(hour, minute)).toInstant(zone)
            // Same-day entries must not be later than "now".
            if (isCurrentMonth && day == lastDay && at > today) {
                return Instant.fromEpochMilliseconds(today.toEpochMilliseconds() - random.nextLong(5, 120) * 60_000)
            }
            return at
        }

        fun add(type: TransactionType, category: String, from: String, usd: Double, day: Int, to: String? = null, repeat: RecurringFrequency? = null, hour: Int? = null) {
            val date = (if (hour != null) at(day, hour) else at(day)) ?: return
            out += DemoTransaction(type, category, from, to, round2(usd), date, repeat)
        }

        fun range(min: Double, max: Double) = min + random.nextDouble() * (max - min)

        // Past months spread over the whole month; the current one over the days so far (lastDay),
        // so it looks lived-in even when loaded on the 1st.
        fun days(count: Int): List<Int> = (1..lastDay).shuffled(random).take(count).sorted()

        // Small daily things happen on every day so far; bigger buys are thinned out, at least one.
        fun occasional(count: Int): List<Int> = days((count * lastDay / daysInMonth).coerceAtLeast(1))

        val bank = DemoAccountId.BANK
        val card = DemoAccountId.CARD
        val cash = DemoAccountId.CASH

        // ── Income ──
        add(TransactionType.INCOME, DemoCategory.SALARY, bank, 3_100.0, day = 1, repeat = RecurringFrequency.MONTHLY, hour = 9)
        if (monthsAgo % 2 == 1) add(TransactionType.INCOME, DemoCategory.GIFT, cash, range(50.0, 150.0), days(1).first())
        days(1).forEach { add(TransactionType.INCOME, DemoCategory.COUPONS, card, range(5.0, 20.0), it) }

        // ── Bills ──
        add(TransactionType.EXPENSE, DemoCategory.UTILITIES, bank, range(62.0, 108.0), day = 3) // electricity
        add(TransactionType.EXPENSE, DemoCategory.UTILITIES, bank, 45.0, day = 5, repeat = RecurringFrequency.MONTHLY) // internet
        add(TransactionType.EXPENSE, DemoCategory.ENTERTAINMENT, card, 15.99, day = 8, repeat = RecurringFrequency.MONTHLY) // streaming
        add(TransactionType.EXPENSE, DemoCategory.HEALTH, card, 35.0, day = 10, repeat = RecurringFrequency.MONTHLY) // gym
        add(TransactionType.EXPENSE, DemoCategory.UTILITIES, bank, 30.0, day = 20) // phone

        // ── Moving money ──
        add(TransactionType.TRANSFER, DemoCategory.UTILITIES, bank, 850.0, day = 12, to = card) // card payment
        // ATM: mid-month, but first thing on the 1st for the current month so cash is there to spend.
        add(TransactionType.TRANSFER, DemoCategory.UTILITIES, bank, 300.0, day = if (isCurrentMonth) 1 else 15, to = cash, hour = if (isCurrentMonth) 0 else null)

        // ── Everyday spending ──
        val groceryStart = (2 + random.nextInt(0, 5)).coerceAtMost(lastDay)
        for (day in groceryStart..31 step 7) add(TransactionType.EXPENSE, DemoCategory.FOOD, card, range(54.0, 118.0), day)
        days(5).forEach { add(TransactionType.EXPENSE, DemoCategory.FOOD, if (random.nextBoolean()) card else cash, range(18.0, 58.0), it, hour = random.nextInt(12, 22)) }
        days(6).forEach { add(TransactionType.EXPENSE, DemoCategory.FOOD, cash, range(3.5, 8.5), it, hour = random.nextInt(8, 11)) }
        days(8).forEach { add(TransactionType.EXPENSE, DemoCategory.TRANSPORTATION, if (random.nextInt(3) == 0) card else cash, range(6.0, 48.0), it) }
        occasional(random.nextInt(2, 4)).forEach { add(TransactionType.EXPENSE, DemoCategory.SHOPPING, card, range(24.0, 140.0), it) }
        occasional(random.nextInt(1, 3)).forEach { add(TransactionType.EXPENSE, DemoCategory.CLOTHING, card, range(29.0, 95.0), it) }
        occasional(random.nextInt(1, 3)).forEach { add(TransactionType.EXPENSE, DemoCategory.ENTERTAINMENT, card, range(14.0, 32.0), it, hour = random.nextInt(17, 22)) }
        days(1).forEach { add(TransactionType.EXPENSE, DemoCategory.HEALTH, cash, range(9.0, 35.0), it) }
        if (monthsAgo == 1) days(1).forEach { add(TransactionType.EXPENSE, DemoCategory.LEISURE, card, range(240.0, 420.0), it) } // weekend trip

        return out
    }

    /** The latest occurrence of each repeating item keeps its [DemoTransaction.repeat]; earlier ones drop it. */
    private fun markLatestRepeats(sorted: List<DemoTransaction>): List<DemoTransaction> {
        val latestIndex = mutableMapOf<String, Int>()
        sorted.forEachIndexed { i, t -> if (t.repeat != null) latestIndex[repeatKey(t)] = i }
        return sorted.mapIndexed { i, t -> if (t.repeat != null && latestIndex[repeatKey(t)] != i) t.copy(repeat = null) else t }
    }

    private fun repeatKey(t: DemoTransaction) = "${t.categoryId}|${t.fromAccountId}|${t.amountUsd}|${t.repeat}"

    private fun round2(v: Double) = roundHalfUp(v * 100.0) / 100.0
}

/** Converts the USD sample amounts into believable amounts in another currency. */
object DemoCurrency {
    /** Rough rates, only so the numbers look normal for that country — not for anything financial. */
    private val USD_TO = mapOf(
        "USD" to 1.0, "EUR" to 0.92, "GBP" to 0.79, "INR" to 84.0, "JPY" to 150.0, "KRW" to 1_380.0,
        "CNY" to 7.2, "IDR" to 16_000.0, "VND" to 25_000.0, "RUB" to 92.0, "TRY" to 34.0, "PLN" to 4.0,
        "BRL" to 5.5, "SAR" to 3.75, "AED" to 3.67, "EGP" to 49.0, "MXN" to 18.0, "CAD" to 1.37,
        "AUD" to 1.52, "CHF" to 0.88,
    )

    fun convert(usd: Double, currencyCode: String, fractionDigits: Int): Double {
        val rate = USD_TO[currencyCode.uppercase()] ?: 1.0
        val value = usd * rate
        val step = when {
            rate >= 5_000 -> 1_000.0
            rate >= 500 -> 100.0
            rate >= 50 -> 10.0
            rate >= 5 -> 1.0
            fractionDigits == 0 -> 1.0
            else -> 0.01
        }
        val rounded = roundHalfUp(value / step) * step
        return if (step < 1) roundHalfUp(rounded * 100.0) / 100.0 else rounded
    }
}

/** Java's Math.round (half up), as a Double: the generator's numbers stay the same on every platform. */
internal fun roundHalfUp(value: Double): Double = kotlin.math.floor(value + 0.5)
