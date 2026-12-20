package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Clock
import org.junit.Test

class TransactionDraftParserTest {

    private fun category(id: String, name: String, type: CategoryType, key: String? = null) = Category(
        id = id,
        name = name,
        type = type,
        storedIcon = StoredIcon(name = "ic_category", backgroundColor = "#000000"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = key,
    )

    private val categories = listOf(
        category("2", "Clothing", CategoryType.EXPENSE, "clothing"),
        category("3", "Food", CategoryType.EXPENSE, "food"),
        category("9", "Salary", CategoryType.INCOME, "salary"),
    )

    @Test
    fun `expense sentence is parsed without any network`() {
        val draft = TransactionDraftParser.parse("today my expense cloth purchase amount 30000", categories)

        assertThat(draft).isNotNull()
        assertThat(draft!!.type).isEqualTo(TransactionType.EXPENSE)
        assertThat(draft.amount).isEqualTo(30000.0)
        assertThat(draft.category?.id).isEqualTo("2")
        assertThat(draft.dayOffset).isEqualTo(0)
    }

    @Test
    fun `income yesterday and formatted amounts are parsed`() {
        val draft = TransactionDraftParser.parse("yesterday my salary income 5,000.50", categories)

        assertThat(draft!!.type).isEqualTo(TransactionType.INCOME)
        assertThat(draft.amount).isEqualTo(5000.50)
        assertThat(draft.category?.id).isEqualTo("9")
        assertThat(draft.dayOffset).isEqualTo(-1)
    }

    @Test
    fun `an unknown category still yields a usable draft`() {
        val draft = TransactionDraftParser.parse("pizza 250", categories)

        assertThat(draft!!.amount).isEqualTo(250.0)
        assertThat(draft.category).isNull()
    }

    @Test
    fun `a sentence without an amount is rejected`() {
        assertThat(TransactionDraftParser.parse("today cloth purchase", categories)).isNull()
    }
}
