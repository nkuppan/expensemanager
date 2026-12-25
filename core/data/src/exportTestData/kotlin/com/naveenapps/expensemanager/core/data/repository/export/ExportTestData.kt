package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.ExchangeRateSnapshot
import com.naveenapps.expensemanager.core.model.ExchangeRateSource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** Transactions for the export tests, including the awkward text exports must survive. */
internal object ExportTestData {

    val NOW: Instant = Instant.parse("2026-03-14T09:26:53Z")

    val fixedClock: Clock = object : Clock {
        override fun now(): Instant = NOW
    }

    fun category(name: String, type: CategoryType, defaultKey: String? = null) = Category(
        id = "c-$name",
        name = name,
        type = type,
        storedIcon = StoredIcon(name = "", backgroundColor = ""),
        createdOn = NOW,
        updatedOn = NOW,
        defaultKey = defaultKey,
    )

    fun account(name: String, type: AccountType = AccountType.REGULAR, currencyCode: String = "USD") = Account(
        id = "a-$name",
        name = name,
        type = type,
        storedIcon = StoredIcon(name = "", backgroundColor = ""),
        createdOn = NOW,
        updatedOn = NOW,
        currencyCode = currencyCode,
    )

    fun transaction(
        type: TransactionType,
        amount: Double,
        category: Category,
        from: Account,
        to: Account? = null,
        notes: String = "",
        createdOn: Instant = NOW,
        rate: Double? = null,
    ) = Transaction(
        id = "t-${createdOn.toEpochMilliseconds()}-$notes",
        notes = notes,
        categoryId = category.id,
        fromAccountId = from.id,
        toAccountId = to?.id,
        amount = Amount(amount),
        imagePath = "",
        type = type,
        createdOn = createdOn,
        updatedOn = createdOn,
        category = category,
        fromAccount = from,
        toAccount = to,
        fromCurrencyCode = from.currencyCode,
        toCurrencyCode = (to ?: from).currencyCode,
        rateSnapshot = rate?.let {
            ExchangeRateSnapshot(
                id = "r-$notes",
                source = ExchangeRateSource.USER,
                provider = null,
                baseCode = from.currencyCode,
                quoteCode = (to ?: from).currencyCode,
                rate = it,
                capturedAt = createdOn.toEpochMilliseconds(),
            )
        },
    )

    private val salary = category("Salary", CategoryType.INCOME)
    private val food = category("Food", CategoryType.EXPENSE, defaultKey = "food")
    private val bonus = category("+Bonus", CategoryType.INCOME)
    private val transfer = category("Transfer", CategoryType.EXPENSE)
    private val bank = account("Bank, main")
    private val card = account("-2", AccountType.CREDIT)
    private val home = account("@home")
    private val wallet = account("محفظة 💰")

    /** Quotes, commas, newlines, formula prefixes, scripts, emoji, rounding, a transfer, -0.0. */
    fun tricky(): List<Transaction> = listOf(
        transaction(TransactionType.INCOME, 1234.5, salary, bank, notes = "March salary"),
        transaction(TransactionType.EXPENSE, 12.345, food, card, notes = "He said \"hi\", then left\nsecond line", createdOn = NOW - 3.hours),
        transaction(TransactionType.EXPENSE, 0.005, food, bank, notes = "=HYPERLINK(\"http://x\")", createdOn = NOW - 25.hours),
        transaction(TransactionType.INCOME, 1_000_000_000.0, bonus, home, notes = "+1 bonus", createdOn = NOW - 40.minutes),
        transaction(TransactionType.TRANSFER, 250.0, transfer, bank, to = home, notes = "@move", createdOn = NOW - 400.hours),
        transaction(TransactionType.EXPENSE, 0.0, food, wallet, notes = "Coffee ☕ 🎉 قهوة चाय コーヒー", createdOn = NOW - 9000.hours),
        transaction(TransactionType.EXPENSE, 99.99, food, wallet, notes = "\tTabbed", createdOn = NOW - 30.minutes),
        transaction(TransactionType.EXPENSE, 7.0, food, bank, notes = "\r\nCR first", createdOn = NOW - 1.minutes),
        transaction(TransactionType.EXPENSE, 3.5, food, bank, notes = "", createdOn = NOW - 2.hours),
    )

    /** [count] ordinary transactions, some with names too long for their PDF column. */
    fun many(count: Int): List<Transaction> = List(count) { index ->
        val long = index % 7 == 0
        transaction(
            type = if (index % 3 == 0) TransactionType.INCOME else TransactionType.EXPENSE,
            amount = 10.0 + index * 1.25,
            category = if (long) category("A very long category name that will not fit", CategoryType.EXPENSE) else food,
            from = if (long) account("Joint savings account with a long name") else bank,
            notes = if (long) "A note long enough to be clipped at the right edge of the page in the PDF, #$index" else "Row $index",
            createdOn = NOW - (index * 5).hours,
        )
    }
}

/** Plain, predictable texts so tests can assert exact output. */
internal class FakeExportText : ExportText {
    override fun label(label: ExportLabel): String = label.name

    override fun date(instant: Instant): String = instant.toString().substringBefore('T')

    override fun time(instant: Instant): String = instant.toString().substringAfter('T').take(5)

    override fun amount(value: Double): String {
        val cents = kotlin.math.round(value * 100).toLong()
        val sign = if (value < 0 || (value == 0.0 && 1.0 / value < 0)) "-" else ""
        val abs = kotlin.math.abs(cents)
        return "$sign${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }

    override fun enumName(value: Enum<*>): String = value.name.lowercase()

    override fun categoryName(category: Category): String = category.defaultKey?.let { "[$it]" } ?: category.name
}
