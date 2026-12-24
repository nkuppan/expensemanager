package com.naveenapps.expensemanager.feature.budget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.feature.budget.resources.Res as BudgetRes
import com.naveenapps.expensemanager.feature.budget.resources.budget_title_period
import com.naveenapps.expensemanager.feature.budget.resources.budget_title_this_month
import com.naveenapps.expensemanager.feature.budget.resources.budget_title_this_year
import org.jetbrains.compose.resources.stringResource

/** The budget's name as shown on screen, translated and with the month in the user's locale. */
@Composable
fun BudgetTitle.text(): String = when (this) {
    is BudgetTitle.Custom -> name

    BudgetTitle.ThisMonth -> stringResource(BudgetRes.string.budget_title_this_month)

    BudgetTitle.ThisYear -> stringResource(BudgetRes.string.budget_title_this_year)

    is BudgetTitle.Month -> {
        val format = rememberMonthYearFormatter()
        stringResource(BudgetRes.string.budget_title_period, remember(firstDay, format) { format(firstDay) })
    }

    is BudgetTitle.Period -> stringResource(BudgetRes.string.budget_title_period, label)
}
