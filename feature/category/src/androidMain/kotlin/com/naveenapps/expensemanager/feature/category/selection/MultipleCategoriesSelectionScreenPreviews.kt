package com.naveenapps.expensemanager.feature.category.selection

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.common.utils.localizedCategoryName
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItem
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItemDefaults
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.MultiSelectionSheet
import com.naveenapps.expensemanager.core.designsystem.ui.utils.displayName
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.feature.category.list.getRandomCategoryData
import org.koin.compose.viewmodel.koinViewModel

@Preview
@Composable
private fun MultipleCategoriesSelectionScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        MultipleCategorySelectionViewContent(
            categories = getRandomCategoryData(),
            selectedCategories = getRandomCategoryData(),
            onApplyChanges = {},
            onSetSelection = { _, _ -> },
            onItemSelection = null,
        )
    }
}
