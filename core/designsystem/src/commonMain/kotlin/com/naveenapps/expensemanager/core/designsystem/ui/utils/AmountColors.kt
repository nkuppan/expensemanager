package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.theme.LocalExpenseManagerColors

// Shared since OpenSpec change move-analysis-to-common (were in androidMain ThemeUtils.kt).

@Composable
fun getIncomeColor() = LocalExpenseManagerColors.current.income

@Composable
fun getExpenseColor() = LocalExpenseManagerColors.current.expense
