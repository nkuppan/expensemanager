package com.naveenapps.expensemanager.demo

import androidx.appcompat.app.AppCompatDelegate
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.AddBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.AddCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.country.GetCountriesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.debt.SaveDebtEntryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.CreateRecurringTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.PlanRecurringTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.BASE_CATEGORY_LIST
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetPreloadStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.naveenapps.expensemanager.core.foundation.toMonthAndYearKey
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Budget
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.toMilli
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import java.util.Locale
import java.util.UUID
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext

/**
 * DEBUG BUILDS ONLY. Replaces everything in the app with [DemoDataGenerator]'s sample data,
 * going through the normal use cases so balances, budgets and recurring rules behave exactly
 * as if a person had entered them.
 */
class DemoDataSeeder {

    data class Result(val transactions: Int, val currencyCode: String, val language: String)

    /**
     * @param currencyCode ISO code such as "INR"; null = the currency already chosen in the app.
     * @param language "de", "ja"…; null = the app's chosen language (or the device's).
     */
    suspend fun seed(currencyCode: String?, language: String?, months: Int): Result {
        val koin = GlobalContext.get()
        val now = Clock.System.now()

        // 1. Start from an empty database (same tables a fresh install has).
        withContext(Dispatchers.IO) { koin.get<ExpenseManagerDatabase>().clearAllTables() }

        // 2. Built-in categories, exactly like a first launch.
        val addCategory = koin.get<AddCategoryUseCase>()
        BASE_CATEGORY_LIST.forEach { addCategory(it.copy(createdOn = now, updatedOn = now)) }

        // 3. Currency.
        val lang = (language ?: appLanguage()).lowercase(Locale.ROOT)
        val currency = resolveCurrency(currencyCode)
        koin.get<SaveCurrencyUseCase>()(currency)
        val fractionDigits = runCatching { java.util.Currency.getInstance(currency.code).defaultFractionDigits }.getOrDefault(2)
        fun money(usd: Double) = DemoCurrency.convert(usd, currency.code, fractionDigits.coerceAtLeast(0))

        // 4. Accounts, with names in the screenshot language.
        val addAccount = koin.get<AddAccountUseCase>()
        val plan = DemoDataGenerator.generate(today = now, months = months)
        plan.accounts.forEachIndexed { index, demo ->
            addAccount(
                Account(
                    id = demo.id,
                    name = DemoAccountNames.name(demo.kind, lang),
                    type = demo.type,
                    storedIcon = StoredIcon(name = demo.iconName, backgroundColor = demo.color),
                    createdOn = now,
                    updatedOn = now,
                    sequence = index,
                    amount = money(demo.openingUsd),
                    creditLimit = money(demo.creditLimitUsd),
                    currencyCode = currency.code,
                ),
            )
        }

        // 5. Transactions (oldest first, so balances build up in order) and recurring rules.
        val addTransaction = koin.get<AddTransactionUseCase>()
        val createRecurring = koin.get<CreateRecurringTransactionUseCase>()
        plan.transactions.forEach { demo ->
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                notes = "",
                categoryId = demo.categoryId,
                fromAccountId = demo.fromAccountId,
                toAccountId = demo.toAccountId,
                amount = Amount(money(demo.amountUsd)),
                imagePath = "",
                type = demo.type,
                createdOn = demo.date,
                updatedOn = demo.date,
                fromCurrencyCode = currency.code,
                toCurrencyCode = currency.code,
            )
            addTransaction(transaction)
            demo.repeat?.let { createRecurring(transaction, it) }
        }

        // 6. Budgets for every month shown.
        val addBudget = koin.get<AddBudgetUseCase>()
        plan.budgets.forEach { demo ->
            addBudget(
                Budget(
                    id = UUID.randomUUID().toString(),
                    amount = money(demo.amountUsd),
                    selectedMonth = demo.month.toMonthAndYearKey(),
                    categories = demo.categoryIds,
                    accounts = emptyList(),
                    isAllAccountsSelected = true,
                    isAllCategoriesSelected = demo.categoryIds.isEmpty(),
                    createdOn = now,
                    updatedOn = now,
                    currencyCode = currency.code,
                ),
            )
        }

        // 7. Lent and borrowed. The first entry for a person creates them.
        val saveDebtEntry = koin.get<SaveDebtEntryUseCase>()
        val personIds = mutableMapOf<DemoPerson, String>()
        plan.debts.forEach { demo ->
            val result = saveDebtEntry(
                entryId = null,
                personId = personIds[demo.person],
                personName = DemoDebtNames.name(demo.person, lang),
                kind = demo.kind,
                amountMilli = money(demo.amountUsd).toMilli(),
                accountId = demo.accountId,
                date = demo.date,
                dueDate = demo.dueDate,
                note = "",
            )
            check(result is Resource.Success) { "Couldn't add a sample debt entry" }
            personIds[demo.person] = result.data.personId
        }

        // 8. Planned repeating entries: rules only, logged by the app on their day.
        val planRecurring = koin.get<PlanRecurringTransactionUseCase>()
        plan.planned.forEach { demo ->
            planRecurring(
                transaction = Transaction(
                    id = UUID.randomUUID().toString(),
                    notes = DemoPlannedNotes.note(demo.note, lang),
                    categoryId = demo.categoryId,
                    fromAccountId = demo.fromAccountId,
                    toAccountId = demo.toAccountId,
                    amount = Amount(money(demo.amountUsd)),
                    imagePath = "",
                    type = demo.type,
                    createdOn = demo.firstDate,
                    updatedOn = now,
                    fromCurrencyCode = currency.code,
                    toCurrencyCode = currency.code,
                ),
                frequency = demo.frequency,
            )
        }

        // 9. Skip first-run prompts that would cover the screenshots.
        koin.get<SetPreloadStatusUseCase>()(true)
        koin.get<SetOnboardingStatusUseCase>()(true)
        koin.get<ReminderTimeRepository>().setNotificationPrimerShown()
        koin.get<FeedbackRepository>().setFirstSaveCelebrationPending(false)

        return Result(plan.transactions.size, currency.code, lang)
    }

    private fun appLanguage(): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val locale = if (!appLocales.isEmpty) appLocales[0] else null
        return (locale ?: Locale.getDefault()).language
    }

    private suspend fun resolveCurrency(requested: String?): Currency {
        val koin = GlobalContext.get()
        if (requested == null) {
            // Keep whatever the user picked in Settings → Currency (symbol position included).
            val current = koin.get<GetCurrencyUseCase>()().first()
            if (current.code.isNotBlank()) return current
        }
        val code = requested?.uppercase(Locale.ROOT)
            ?: runCatching { java.util.Currency.getInstance(Locale.getDefault()).currencyCode }.getOrNull()
            ?: "USD"
        val countries = koin.get<GetCountriesUseCase>()()
        return countries.firstOrNull { it.currency.code.equals(code, ignoreCase = true) }?.currency
            ?: countries.first { it.currency.code == "USD" }.currency
    }
}

/** Account names in each of the app's 16 languages, so localized screenshots don't show English. */
object DemoAccountNames {
    private val NAMES: Map<String, Triple<String, String, String>> = mapOf(
        // language to (bank, credit card, cash)
        "en" to Triple("Bank account", "Credit card", "Cash"),
        "ar" to Triple("الحساب البنكي", "بطاقة ائتمان", "نقدًا"),
        "de" to Triple("Girokonto", "Kreditkarte", "Bargeld"),
        "es" to Triple("Cuenta bancaria", "Tarjeta de crédito", "Efectivo"),
        "fr" to Triple("Compte bancaire", "Carte de crédit", "Espèces"),
        "hi" to Triple("बैंक खाता", "क्रेडिट कार्ड", "नकद"),
        "id" to Triple("Rekening bank", "Kartu kredit", "Tunai"),
        "it" to Triple("Conto corrente", "Carta di credito", "Contanti"),
        "ja" to Triple("銀行口座", "クレジットカード", "現金"),
        "ko" to Triple("은행 계좌", "신용카드", "현금"),
        "pl" to Triple("Konto bankowe", "Karta kredytowa", "Gotówka"),
        "pt" to Triple("Conta bancária", "Cartão de crédito", "Dinheiro"),
        "ru" to Triple("Банковский счёт", "Кредитная карта", "Наличные"),
        "tr" to Triple("Banka hesabı", "Kredi kartı", "Nakit"),
        "vi" to Triple("Tài khoản ngân hàng", "Thẻ tín dụng", "Tiền mặt"),
        "zh" to Triple("银行账户", "信用卡", "现金"),
    )

    fun name(kind: DemoAccountKind, language: String): String {
        val names = NAMES[language.substringBefore('-')] ?: NAMES.getValue("en")
        return when (kind) {
            DemoAccountKind.BANK -> names.first
            DemoAccountKind.CARD -> names.second
            DemoAccountKind.CASH -> names.third
        }
    }
}

/** Made-up people for lent and borrowed, in each of the app's languages. */
object DemoDebtNames {
    // In DemoPerson order.
    private val NAMES: Map<String, List<String>> = mapOf(
        "en" to listOf("Alex", "Sam", "Priya", "Jordan", "Maria"),
        "ar" to listOf("أحمد", "سارة", "ليلى", "عمر", "نور"),
        "de" to listOf("Lukas", "Anna", "Jonas", "Marie", "Felix"),
        "es" to listOf("Carlos", "Lucía", "Javier", "Sofía", "Diego"),
        "fr" to listOf("Lucas", "Emma", "Hugo", "Chloé", "Louis"),
        "hi" to listOf("राहुल", "प्रिया", "अमित", "नेहा", "विक्रम"),
        "id" to listOf("Budi", "Siti", "Agus", "Dewi", "Rizki"),
        "it" to listOf("Marco", "Giulia", "Luca", "Sara", "Matteo"),
        "ja" to listOf("佐藤", "鈴木", "高橋", "田中", "伊藤"),
        "ko" to listOf("민준", "서연", "지훈", "수빈", "도윤"),
        "pl" to listOf("Piotr", "Anna", "Krzysztof", "Kasia", "Marek"),
        "pt" to listOf("João", "Ana", "Pedro", "Beatriz", "Lucas"),
        "ru" to listOf("Иван", "Анна", "Сергей", "Мария", "Олег"),
        "tr" to listOf("Mehmet", "Ayşe", "Emre", "Zeynep", "Can"),
        "vi" to listOf("Minh", "Lan", "Hùng", "Mai", "Tuấn"),
        "zh" to listOf("小明", "小红", "王伟", "李娜", "张强"),
    )

    fun name(person: DemoPerson, language: String): String = (NAMES[language.substringBefore('-')] ?: NAMES.getValue("en"))[person.ordinal]
}

/** Notes of the planned repeating entries, in each of the app's languages. */
object DemoPlannedNotes {
    // In DemoNote order.
    private val NOTES: Map<String, List<String>> = mapOf(
        "en" to listOf("Rent", "Bus fare", "Milk delivery", "Cash withdrawal", "Insurance"),
        "ar" to listOf("الإيجار", "أجرة الحافلة", "توصيل الحليب", "سحب نقدي", "التأمين"),
        "de" to listOf("Miete", "Busfahrt", "Milchlieferung", "Bargeldabhebung", "Versicherung"),
        "es" to listOf("Alquiler", "Autobús", "Reparto de leche", "Retiro de efectivo", "Seguro"),
        "fr" to listOf("Loyer", "Ticket de bus", "Livraison de lait", "Retrait d’espèces", "Assurance"),
        "hi" to listOf("किराया", "बस का किराया", "दूध", "नकद निकासी", "बीमा"),
        "id" to listOf("Sewa rumah", "Ongkos bus", "Antar susu", "Tarik tunai", "Asuransi"),
        "it" to listOf("Affitto", "Biglietto del bus", "Consegna del latte", "Prelievo", "Assicurazione"),
        "ja" to listOf("家賃", "バス代", "牛乳の宅配", "現金引き出し", "保険"),
        "ko" to listOf("월세", "버스 요금", "우유 배달", "현금 인출", "보험"),
        "pl" to listOf("Czynsz", "Bilet autobusowy", "Dostawa mleka", "Wypłata gotówki", "Ubezpieczenie"),
        "pt" to listOf("Aluguel", "Ônibus", "Entrega de leite", "Saque", "Seguro"),
        "ru" to listOf("Аренда", "Проезд", "Доставка молока", "Снятие наличных", "Страховка"),
        "tr" to listOf("Kira", "Otobüs ücreti", "Süt teslimatı", "Para çekme", "Sigorta"),
        "vi" to listOf("Tiền nhà", "Vé xe buýt", "Giao sữa", "Rút tiền mặt", "Bảo hiểm"),
        "zh" to listOf("房租", "公交费", "牛奶配送", "取现", "保险"),
    )

    fun note(note: DemoNote, language: String): String = (NOTES[language.substringBefore('-')] ?: NOTES.getValue("en"))[note.ordinal]
}
