package com.naveenapps.expensemanager.core.designsystem.em

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.BudgetStatus

/** Colour for an amount's meaning: income green for money in (or zero), expense red for money out. */
@Composable
@ReadOnlyComposable
fun emColorOf(tone: AmountTone): Color = when (tone) {
    AmountTone.POSITIVE -> EmTheme.colors.income
    AmountTone.NEGATIVE -> EmTheme.colors.expense
}

/** Colour for a budget's [BudgetStatus]: the budget tokens (green, light green, orange, red). */
@Composable
@ReadOnlyComposable
fun emColorOf(status: BudgetStatus): Color = when (status) {
    BudgetStatus.SAFE -> EmTheme.colors.budgetSafe
    BudgetStatus.WATCH -> EmTheme.colors.budgetWatch
    BudgetStatus.RISK -> EmTheme.colors.budgetRisk
    BudgetStatus.OVER -> EmTheme.colors.budgetOver
}
