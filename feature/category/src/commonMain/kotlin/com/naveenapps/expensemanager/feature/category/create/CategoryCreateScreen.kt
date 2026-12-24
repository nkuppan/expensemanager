package com.naveenapps.expensemanager.feature.category.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.components.IconAndColorComponent
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomActionBar
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmDeleteConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSection
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.ui.utils.categoryName
import com.naveenapps.expensemanager.core.designsystem.ui.utils.rememberPlatformImagePicker
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.feature.category.resources.Res as CategoryRes
import com.naveenapps.expensemanager.feature.category.resources.appearance
import com.naveenapps.expensemanager.feature.category.resources.category_delete_message
import com.naveenapps.expensemanager.feature.category.resources.category_name
import com.naveenapps.expensemanager.feature.category.resources.category_name_error
import com.naveenapps.expensemanager.feature.category.resources.category_type
import com.naveenapps.expensemanager.feature.category.resources.create_category
import com.naveenapps.expensemanager.feature.category.resources.default_category_name_locked_message
import com.naveenapps.expensemanager.feature.category.resources.delete
import com.naveenapps.expensemanager.feature.category.resources.details
import com.naveenapps.expensemanager.feature.category.resources.edit_category
import com.naveenapps.expensemanager.feature.category.resources.error_delete_failed
import com.naveenapps.expensemanager.feature.category.resources.error_save_failed
import com.naveenapps.expensemanager.feature.category.resources.save
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CategoryCreateScreen(
    viewModel: CategoryCreateViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.errorMessage) { error ->
        coroutineScope.launch {
            val message = getString(
                when (error) {
                    CategoryCreateError.SAVE_FAILED -> CategoryRes.string.error_save_failed
                    CategoryCreateError.DELETE_FAILED -> CategoryRes.string.error_delete_failed
                },
            )
            snackbarHostState.showSnackbar(message)
        }
    }

    val imagePicker = rememberPlatformImagePicker(
        createCaptureUri = viewModel::createImageCaptureUri,
        onImagePicked = { viewModel.processAction(CategoryCreateAction.ImagePicked(it)) },
    )

    CategoryCreateScreenContentView(
        state = state,
        onAction = viewModel::processAction,
        onCaptureRequested = imagePicker?.onCaptureRequested,
        onGalleryRequested = imagePicker?.onGalleryRequested,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun CategoryCreateScreenContentView(
    state: CategoryCreateState,
    onAction: (CategoryCreateAction) -> Unit,
    onCaptureRequested: (() -> Unit)? = null,
    onGalleryRequested: (() -> Unit)? = null,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    if (state.showDeleteDialog) {
        EmDeleteConfirm(
            onConfirm = { onAction.invoke(CategoryCreateAction.Delete) },
            onDismiss = { onAction.invoke(CategoryCreateAction.DismissDeleteDialog) },
            message = stringResource(CategoryRes.string.category_delete_message),
        )
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(CategoryCreateAction.ClosePage)
                },
                title = if (state.showDeleteButton) {
                    stringResource(CategoryRes.string.edit_category)
                } else {
                    stringResource(CategoryRes.string.create_category)
                },
                actions = {
                    if (state.showDeleteButton) {
                        EmIconButton(
                            icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(CategoryRes.string.delete),
                            onClick = { onAction.invoke(CategoryCreateAction.ShowDeleteDialog) },
                            tint = EmTheme.colors.scheme.error,
                        )
                    }
                },
            )
        },
        bottomBar = {
            EmBottomActionBar(
                primaryText = stringResource(CategoryRes.string.save),
                onPrimaryClick = { onAction.invoke(CategoryCreateAction.Save) },
                primaryIcon = Icons.Default.Done,
            )
        },
    ) { innerPadding ->
        CategoryCreateScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            nameField = state.name,
            categoryTypeField = state.type,
            selectedColorField = state.color,
            selectedIconField = state.icon,
            defaultKey = state.defaultKey,
            customImagePath = state.customImagePath,
            onCaptureRequested = onCaptureRequested,
            onGalleryRequested = onGalleryRequested,
            onRemoveImage = { onAction.invoke(CategoryCreateAction.RemoveImage) },
        )
    }
}

@Composable
private fun CategoryCreateScreen(
    nameField: TextFieldValue<String>,
    categoryTypeField: TextFieldValue<CategoryType>,
    selectedColorField: TextFieldValue<String>,
    selectedIconField: TextFieldValue<String>,
    modifier: Modifier = Modifier,
    defaultKey: String? = null,
    customImagePath: String? = null,
    onCaptureRequested: (() -> Unit)? = null,
    onGalleryRequested: (() -> Unit)? = null,
    onRemoveImage: () -> Unit = {},
) {
    Column(
        modifier = modifier.padding(horizontal = EmTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
    ) {
        EmSection(
            title = stringResource(CategoryRes.string.category_type),
            modifier = Modifier.padding(top = EmTheme.spacing.sm),
        ) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    CategoryTypeSelectionView(
                        modifier = Modifier.fillMaxWidth(),
                        selectedCategoryType = categoryTypeField.value,
                        onCategoryTypeChange = categoryTypeField.onValueChange!!,
                    )
                }
            }
        }

        EmSection(title = stringResource(CategoryRes.string.details)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    val displayName = if (defaultKey != null) categoryName(defaultKey, nameField.value) else nameField.value
                    EmTextField(
                        value = displayName,
                        // Default categories can't be renamed (the field is disabled too). Call the callback;
                        // `if (..) cb else null?.invoke(it)` only returned it, so typing was dropped.
                        onValueChange = { if (defaultKey == null) nameField.onValueChange?.invoke(it) },
                        label = stringResource(CategoryRes.string.category_name),
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameField.valueError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        enabled = defaultKey == null,
                        supportingText = if (nameField.valueError) stringResource(CategoryRes.string.category_name_error) else null,
                        selectAllOnFocus = true,
                    )
                    if (defaultKey != null) {
                        EmText(
                            text = stringResource(CategoryRes.string.default_category_name_locked_message),
                            modifier = Modifier.padding(top = EmTheme.spacing.xs),
                            role = EmTextRole.Supporting,
                            color = EmTextColor.Supporting,
                        )
                    }
                }
            }
        }

        EmSection(title = stringResource(CategoryRes.string.appearance)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    IconAndColorComponent(
                        modifier = Modifier.fillMaxWidth(),
                        selectedColor = selectedColorField.value,
                        selectedIcon = selectedIconField.value,
                        onColorSelection = selectedColorField.onValueChange,
                        onIconSelection = selectedIconField.onValueChange,
                        customImagePath = customImagePath,
                        onCaptureRequested = onCaptureRequested,
                        onGalleryRequested = onGalleryRequested,
                        onRemoveImage = onRemoveImage,
                    )
                }
            }
        }

        // Bottom spacer for FAB clearance
        Spacer(modifier = Modifier.height(72.dp))
    }
}
