package com.naveenapps.expensemanager.feature.category.selection

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItem
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItemDefaults
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.MultiSelectionSheet
import com.naveenapps.expensemanager.core.designsystem.ui.utils.displayName
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.feature.category.list.getRandomCategoryData
import com.naveenapps.expensemanager.feature.category.resources.Res as CategoryRes
import com.naveenapps.expensemanager.feature.category.resources.category_selection_message
import com.naveenapps.expensemanager.feature.category.resources.items_selected
import com.naveenapps.expensemanager.feature.category.resources.search_categories
import com.naveenapps.expensemanager.feature.category.resources.select_category
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MultipleCategoriesSelectionScreen(
    selectedCategories: List<Category>,
    onItemSelection: ((List<Category>, Boolean) -> Unit),
    viewModel: CategorySelectionViewModel = koinViewModel(),
    /** Closes the sheet without applying; shown as an × in the header when set. */
    onClose: (() -> Unit)? = null,
) {
    viewModel.selectAllThisCategory(selectedCategories)

    CategorySelectionView(viewModel, onItemSelection, onClose)
}

@Composable
private fun CategorySelectionView(
    viewModel: CategorySelectionViewModel,
    onItemSelection: ((List<Category>, Boolean) -> Unit)?,
    onClose: (() -> Unit)?,
) {
    val showMessage = rememberShortMessage()
    val emptySelectionMessage = stringResource(CategoryRes.string.category_selection_message)
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategories by viewModel.selectedCategories.collectAsStateWithLifecycle()

    MultipleCategorySelectionViewContent(
        modifier = Modifier,
        categories = categories,
        selectedCategories = selectedCategories,
        onApplyChanges = {
            if (selectedCategories.isNotEmpty()) {
                onItemSelection?.invoke(
                    selectedCategories,
                    selectedCategories.size == categories.size,
                )
            } else {
                showMessage(emptySelectionMessage)
            }
        },
        onSetSelection = viewModel::setSelection,
        onItemSelection = viewModel::selectThisCategory,
        onClose = onClose,
    )
}

@Composable
internal fun MultipleCategorySelectionViewContent(
    categories: List<Category>,
    selectedCategories: List<Category>,
    onApplyChanges: (() -> Unit),
    onSetSelection: ((List<Category>, Boolean) -> Unit),
    modifier: Modifier = Modifier,
    onItemSelection: ((Category, Boolean) -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    // Search only narrows what's listed; "Select all" acts on what's listed.
    var query by rememberSaveable { mutableStateOf("") }
    val displayNames = categories.associate { it.id to it.displayName() }
    val visibleCategories = remember(categories, query, displayNames) {
        val search = query.trim()
        if (search.isEmpty()) {
            categories
        } else {
            categories.filter { category ->
                displayNames[category.id].orEmpty().contains(search, ignoreCase = true)
            }
        }
    }
    val selectedIds = remember(selectedCategories) { selectedCategories.map { it.id }.toSet() }
    val selectedVisible = visibleCategories.count { it.id in selectedIds }
    val selectAllState = when {
        visibleCategories.isEmpty() || selectedVisible == 0 -> ToggleableState.Off
        selectedVisible == visibleCategories.size -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }

    MultiSelectionSheet(
        title = stringResource(CategoryRes.string.select_category),
        searchPlaceholder = stringResource(CategoryRes.string.search_categories),
        query = query,
        onQueryChange = { query = it },
        selectedText = pluralStringResource(
            CategoryRes.plurals.items_selected,
            quantity = selectedCategories.size,
            selectedCategories.size,
        ),
        selectAllState = selectAllState,
        onSelectAllClick = { onSetSelection(visibleCategories, selectAllState != ToggleableState.On) },
        showNoResults = visibleCategories.isEmpty() && query.isNotBlank(),
        onDone = onApplyChanges,
        onClose = onClose,
        modifier = modifier,
    ) {
        items(visibleCategories, key = { it.id }) { category ->
            val isSelected = category.id in selectedIds
            CategoryItem(
                name = category.displayName(),
                icon = category.storedIcon.name,
                iconBackgroundColor = category.storedIcon.backgroundColor,
                customImagePath = category.storedIcon.customImagePath,
                selected = isSelected,
                onClick = {
                    onItemSelection?.invoke(category, isSelected.not())
                },
                trailingContent = {
                    CategoryItemDefaults.MultiCheckedTrailing(isSelected)
                },
            )
        }
    }
}
