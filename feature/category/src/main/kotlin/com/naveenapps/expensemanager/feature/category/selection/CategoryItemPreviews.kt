package com.naveenapps.expensemanager.feature.category.selection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItem
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItemDefaults
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.filter.type.getCategory

@EmPreviews
@Composable
fun CategoryItemPreview() {
    val category = getCategory(0)
    ExpenseManagerPreviewTheme {
        // List screen — chevron
        CategoryItem(
            name = category.name,
            icon = category.storedIcon.name,
            iconBackgroundColor = category.storedIcon.backgroundColor,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { },
            trailingContent = { CategoryItemDefaults.ChevronTrailing() },
        )

        // Selection screen — checkmark
        CategoryItem(
            name = category.name,
            icon = category.storedIcon.name,
            iconBackgroundColor = category.storedIcon.backgroundColor,
            selected = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { },
            trailingContent = { CategoryItemDefaults.MultiCheckedTrailing(true) },
        )
        CategoryItem(
            name = category.name,
            icon = category.storedIcon.name,
            iconBackgroundColor = category.storedIcon.backgroundColor,
            selected = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { },
            trailingContent = { CategoryItemDefaults.MultiCheckedTrailing(false) },
        )

        // Custom end icon
        CategoryItem(
            name = category.name,
            icon = category.storedIcon.name,
            iconBackgroundColor = category.storedIcon.backgroundColor,
            modifier = Modifier.fillMaxWidth(),
            trailingContent = { CategoryItemDefaults.IconTrailing(Icons.Default.Edit) },
        )
    }
}
