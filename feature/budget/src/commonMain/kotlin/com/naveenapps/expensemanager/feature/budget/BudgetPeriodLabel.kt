package com.naveenapps.expensemanager.feature.budget

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.model.BudgetPeriod
import com.naveenapps.expensemanager.feature.budget.resources.Res as BudgetRes
import com.naveenapps.expensemanager.feature.budget.resources.annual
import com.naveenapps.expensemanager.feature.budget.resources.monthly
import org.jetbrains.compose.resources.stringResource

/** "Monthly" / "Annual", as shown on the period switch. */
@Composable
fun BudgetPeriod.label(): String = stringResource(
    when (this) {
        BudgetPeriod.MONTHLY -> BudgetRes.string.monthly
        BudgetPeriod.YEARLY -> BudgetRes.string.annual
    },
)
