package com.naveenapps.expensemanager.feature.filter.type

import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TransactionType

data class FilterTypeState(
    val categories: List<Category>,
    val selectedCategories: List<Category>,
    val accounts: List<AccountUiModel>,
    val selectedAccounts: List<AccountUiModel>,
    val transactionTypes: List<TransactionType>,
    val selectedTransactionTypes: List<TransactionType>,
    /** Every tag; the section is hidden while the user has none. */
    val tags: List<Tag> = emptyList(),
    val selectedTags: List<Tag> = emptyList(),
) {
    val selectedCount: Int
        get() = selectedTransactionTypes.size + selectedAccounts.size + selectedCategories.size + selectedTags.size
}
