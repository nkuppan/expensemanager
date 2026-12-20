package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.TransactionType

/**
 * Deterministic offline fallback for "Ask AI". It extracts fields from a sentence with simple
 * rules — the same kind of parsing the app already does for receipt OCR. It never calculates
 * money: the amount is copied out of the sentence verbatim (commas/decimals only).
 *
 * The gateway remains the primary path; this only runs when the gateway is not configured,
 * unreachable, or returned something unusable. No data leaves the device here.
 */
data class LocalTransactionDraft(
    val type: TransactionType,
    val amount: Double,
    val category: Category?,
    val dayOffset: Int,
    val notes: String,
)

object TransactionDraftParser {

    fun parse(text: String, categories: List<Category>): LocalTransactionDraft? {
        val amount = findAmount(text) ?: return null
        val type = findType(text)
        val dayOffset = if (text.contains(YESTERDAY, ignoreCase = true)) -1 else 0
        val categoryType = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        val candidates = categories.filter { it.type == categoryType }
        val category = findCategory(text, candidates)
        return LocalTransactionDraft(type, amount, category, dayOffset, text.trim().take(MAX_NOTES))
    }

    private fun findAmount(text: String): Double? = AMOUNT_REGEX.findAll(text)
        .map { it.value.replace(",", "").toDoubleOrNull() }
        .firstOrNull { it != null && it > 0.0 && it.isFinite() }

    private fun findType(text: String): TransactionType {
        val lower = text.lowercase()
        if (INCOME_WORDS.any { lower.contains(it) }) return TransactionType.INCOME
        return TransactionType.EXPENSE
    }

    private fun findCategory(text: String, candidates: List<Category>): Category? {
        val lower = text.lowercase()
        val words = lower.split(WORD_SPLIT).filter { it.length >= MIN_WORD_LENGTH }
        return candidates.firstOrNull { category ->
            val name = category.name.lowercase()
            words.any { word -> name.contains(word) || word.contains(name) }
        } ?: candidates.firstOrNull { category ->
            category.defaultKey?.let { lower.contains(it) } == true
        }
    }

    private val AMOUNT_REGEX = Regex("""(?<![\d.,])(?:\d{1,3}(?:,\d{3})+|\d+)(?:\.\d{1,2})?(?![\d.])""")
    private val WORD_SPLIT = Regex("[^a-z]+")
    private const val MIN_WORD_LENGTH = 3
    private const val MAX_NOTES = 120
    private const val YESTERDAY = "yesterday"
    private val INCOME_WORDS = listOf("income", "salary", "received", "credited", "got paid")
}
