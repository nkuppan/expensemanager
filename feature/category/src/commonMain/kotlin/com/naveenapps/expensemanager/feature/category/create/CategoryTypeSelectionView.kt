package com.naveenapps.expensemanager.feature.category.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.feature.category.resources.Res as CategoryRes
import com.naveenapps.expensemanager.feature.category.resources.expense
import com.naveenapps.expensemanager.feature.category.resources.income
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategoryTypeSelectionView(
    selectedCategoryType: CategoryType,
    onCategoryTypeChange: ((CategoryType) -> Unit),
    modifier: Modifier = Modifier,
) {
    val types = listOf(CategoryType.INCOME, CategoryType.EXPENSE)
    EmSegmented(
        options = listOf(stringResource(CategoryRes.string.income), stringResource(CategoryRes.string.expense)),
        selectedIndex = types.indexOf(selectedCategoryType),
        onSelect = { onCategoryTypeChange(types[it]) },
        modifier = modifier,
        icons = listOf(Icons.AutoMirrored.Rounded.TrendingDown, Icons.AutoMirrored.Rounded.TrendingUp),
        accents = listOf(EmTheme.colors.income, EmTheme.colors.expense),
    )
}
