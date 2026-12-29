package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.model.Category
import kotlin.time.Instant

/** The texts of an export, in the order they appear: the summary labels, then the columns. */
enum class ExportLabel {
    EXPORTED_ON,
    TOTAL_TRANSACTIONS,
    TOTAL_INCOME,
    TOTAL_EXPENSE,
    NET_BALANCE,
    DATE,
    TIME,
    TRANSACTION_TYPE,
    CATEGORY,
    CATEGORY_TYPE,
    FROM_ACCOUNT,
    ACCOUNT_TYPE,
    TO_ACCOUNT,
    AMOUNT,
    NOTES,

    /** Only when an exported transaction has tags. */
    TAGS,
}

/**
 * Everything in an export that depends on the platform and the user's language: labels, date,
 * time and amount formats, enum display names and the localized names of built-in categories.
 * The content and its order come from [ExportReportBuilder].
 */
interface ExportText {
    fun label(label: ExportLabel): String

    fun date(instant: Instant): String

    fun time(instant: Instant): String

    fun amount(value: Double): String

    /** TransactionType, CategoryType and AccountType. */
    fun enumName(value: Enum<*>): String

    fun categoryName(category: Category): String
}
