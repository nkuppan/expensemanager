package com.naveenapps.expensemanager.feature.transaction.list

data class TransactionListState(
    val transactionListItem: List<TransactionListItem>,
    val searchQuery: String = "",
    // True until the first result arrives, so the empty state doesn't flash on open.
    val isLoading: Boolean = false,
    /** Which dates a search covers. Searching defaults to all time. */
    val searchScope: SearchScope = SearchScope.ALL_TIME,
    /** Count and totals of what a search found; null while not searching. */
    val searchSummary: SearchSummary? = null,
    /** The saved amount range, formatted for its chip; null while no range is set. */
    val amountFilter: AmountFilterLabel? = null,
    /** The amount range sheet while it's open; null when closed. */
    val amountFilterSheet: AmountFilterSheet? = null,
)

/** "₹100 or more", "Up to ₹500" or "₹100 – ₹500": the bounds that are set, formatted. */
data class AmountFilterLabel(
    val min: String?,
    val max: String?,
)

/** What the user is typing in the amount range sheet. An empty box means no limit on that side. */
data class AmountFilterSheet(
    val min: String = "",
    val max: String = "",
    /** The minimum typed is above the maximum, so Apply is off. */
    val showRangeError: Boolean = false,
    /** A range is saved, so Clear has something to remove. */
    val canClear: Boolean = false,
)

enum class SearchScope {
    /** Every transaction, whatever the selected period. */
    ALL_TIME,

    /** Only the period selected in the filter above the list. */
    SELECTED_PERIOD,
}

/** "12 results · Spent ₹4,320 · Earned ₹1,000". A total is null when it's zero. */
data class SearchSummary(
    val count: Int,
    val spent: String?,
    val earned: String?,
)
