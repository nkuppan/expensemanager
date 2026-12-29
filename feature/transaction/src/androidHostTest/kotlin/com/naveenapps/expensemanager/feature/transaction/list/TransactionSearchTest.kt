package com.naveenapps.expensemanager.feature.transaction.list

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.testing.FAKE_CATEGORY
import com.naveenapps.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import kotlin.time.Clock
import org.junit.Test

/**
 * Search on the transaction list matches the category name the user sees, not only the stored one,
 * and the amount as shown or as a plain number.
 */
class TransactionSearchTest {

    // A built-in category: stored in English, shown translated (here, Hindi).
    private val food = FAKE_CATEGORY.copy(name = "Food")
    private val transaction = FAKE_EXPENSE_TRANSACTION.copy(notes = "", category = food)
    private val hindiName: (Category) -> String = { if (it.name == "Food") "खाना" else it.name }

    @Test
    fun matchesTheTranslatedCategoryNameShown() {
        assertThat(transaction.matches("खाना", hindiName)).isTrue()
    }

    @Test
    fun stillMatchesTheStoredEnglishName() {
        assertThat(transaction.matches("foo", hindiName)).isTrue()
    }

    @Test
    fun withoutATranslationOnlyTheStoredNameMatches() {
        assertThat(transaction.matches("खाना")).isFalse()
        assertThat(transaction.matches("food")).isTrue()
    }

    @Test
    fun unrelatedTextDoesNotMatch() {
        assertThat(transaction.matches("किराया", hindiName)).isFalse()
    }

    // ₹1,200.50 as the list shows it.
    private val rent = FAKE_EXPENSE_TRANSACTION.copy(notes = "Rent", amount = Amount(1200.5))
    private val shown = "₹1,200.50"

    @Test
    fun matchesTheAmountAsShown() {
        assertThat(rent.matches("1,200", formattedAmount = shown)).isTrue()
        assertThat(rent.matches("₹1,200.50", formattedAmount = shown)).isTrue()
    }

    @Test
    fun matchesTheAmountAsAPlainNumber() {
        assertThat(rent.matches("1200")).isTrue()
        assertThat(rent.matches("1200.5")).isTrue()
    }

    @Test
    fun aWholeAmountMatchesWithoutDecimals() {
        assertThat(FAKE_EXPENSE_TRANSACTION.copy(notes = "").matches("200")).isTrue()
    }

    @Test
    fun aDifferentAmountDoesNotMatch() {
        assertThat(rent.matches("1300", formattedAmount = shown)).isFalse()
    }

    @Test
    fun matchesATagWithOrWithoutTheHash() {
        val now = Clock.System.now()
        val tagged = rent.copy(tags = listOf(Tag(id = "1", name = "Goa trip", createdOn = now, updatedOn = now)))

        assertThat(tagged.matches("goa")).isTrue()
        assertThat(tagged.matches("#Goa")).isTrue()
        assertThat(rent.matches("goa")).isFalse()
    }
}
