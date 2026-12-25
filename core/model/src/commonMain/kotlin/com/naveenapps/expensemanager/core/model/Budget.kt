package com.naveenapps.expensemanager.core.model

import kotlin.time.Instant

data class Budget(
    val id: String,
    /** What the user called it; null shows an automatic name (see `BudgetTitle`). */
    val name: String? = null,
    val amount: Double = 0.0,
    /**
     * Round-trip key identifying the period this budget covers. For [BudgetPeriod.MONTHLY]
     * budgets this is a month+year key (see `Date.toMonthAndYearKey`); for [BudgetPeriod.YEARLY]
     * budgets this is a year-only key (see `Date.toYear`). Which format applies is determined by
     * [periodType].
     */
    val selectedMonth: String,
    val periodType: BudgetPeriod = BudgetPeriod.MONTHLY,
    val categories: List<String>,
    val accounts: List<String>,
    val isAllAccountsSelected: Boolean,
    val isAllCategoriesSelected: Boolean,
    val createdOn: Instant,
    val updatedOn: Instant,
    /**
     * ISO 4217 code the limit ([amount]) is set in, fixed at creation. Spending from linked
     * accounts in other currencies is converted into it at current rates.
     */
    val currencyCode: String,
)
