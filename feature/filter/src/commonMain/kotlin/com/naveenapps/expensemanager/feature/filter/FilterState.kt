package com.naveenapps.expensemanager.feature.filter

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TransactionType

@Stable
data class FilterState(
    val date: String,
    val dateRangeType: DateRangeType,
    val selectedCategories: List<Category>,
    val selectedAccounts: List<AccountUiModel>,
    val selectedTransactionTypes: List<TransactionType>,
    val showForward: Boolean,
    val showBackward: Boolean,
    val showDateFilter: Boolean,
    val showTypeFilter: Boolean,
    val selectedTags: List<Tag> = emptyList(),
) {
    /** How many filters are on, not counting the period. */
    val activeFilterCount: Int
        get() = selectedTransactionTypes.size + selectedAccounts.size + selectedCategories.size + selectedTags.size
}
