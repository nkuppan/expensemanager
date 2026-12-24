package com.naveenapps.expensemanager.feature.export

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import com.naveenapps.expensemanager.core.designsystem.components.SelectedItemView
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomActionBar
import com.naveenapps.expensemanager.core.designsystem.em.EmModalSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmPickerField
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.feature.account.selection.MultipleAccountSelectionScreen
import com.naveenapps.expensemanager.feature.export.components.ExportFileTypeSelectionView
import com.naveenapps.expensemanager.feature.export.resources.Res
import com.naveenapps.expensemanager.feature.export.resources.all
import com.naveenapps.expensemanager.feature.export.resources.export
import com.naveenapps.expensemanager.feature.export.resources.select_account
import com.naveenapps.expensemanager.feature.export.resources.select_range
import com.naveenapps.expensemanager.feature.filter.datefilter.DateFilterSelectionView
import org.jetbrains.compose.resources.stringResource

/**
 * The export screen's layout. Picking the file's location, sharing it and the messages are
 * platform code (Android: ExportScreen), which passes [onExportClick] and the [snackbarHostState].
 */
@Composable
internal fun ExportScreenContent(
    state: ExportState,
    snackbarHostState: EmSnackbarHostState,
    onAction: (ExportAction) -> Unit,
    onExportClick: () -> Unit,
) {
    if (state.showAccountSelection) {
        EmModalSheet(
            onDismissRequest = { onAction(ExportAction.CloseAccountSelection) },
        ) {
            MultipleAccountSelectionScreen(
                onItemSelection = { selectedAccounts, isAllSelected ->
                    onAction(ExportAction.AccountSelection(selectedAccounts, isAllSelected))
                },
            )
        }
    }

    // Stable lambda references: prevents child composables from recomposing when the
    // parent recomposes for unrelated state changes (e.g. loading indicator).
    val currentOnAction by rememberUpdatedState(onAction)
    val onNavigateBack = remember { { currentOnAction(ExportAction.ClosePage) } }
    val onExportFileTypeChange = remember<(ExportFileType) -> Unit> {
        { fileType -> currentOnAction(ExportAction.ChangeFileType(fileType)) }
    }
    val openAccountSelection = remember { { currentOnAction(ExportAction.OpenAccountSelection) } }

    // Resolved here so the inner composable receives stable String params and can skip
    // recomposition when date/account text hasn't changed.
    val allText = stringResource(Res.string.all)
    val selectedDateText = state.selectedDateRangeDescription.ifBlank { allText }
    val accountCountText = if (state.isAllAccountSelected) allText else state.selectedAccounts.size.toString()

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = onNavigateBack,
                title = null,
            )
        },
        bottomBar = {
            EmBottomActionBar(
                primaryText = stringResource(Res.string.export),
                onPrimaryClick = onExportClick,
                primaryIcon = Icons.Default.Upload,
            )
        },
    ) { innerPadding ->
        ExportScreenContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            selectedDate = selectedDateText,
            exportFileType = state.fileType,
            accountCount = accountCountText,
            onExportFileTypeChange = onExportFileTypeChange,
            openAccountSelection = openAccountSelection,
        )
    }
}

@Composable
private fun ExportScreenContent(
    selectedDate: String,
    exportFileType: ExportFileType,
    accountCount: String,
    onExportFileTypeChange: (ExportFileType) -> Unit,
    openAccountSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    var showBottomSheet by remember { mutableStateOf(false) }

    if (showBottomSheet) {
        EmModalSheet(
            onDismissRequest = { showBottomSheet = false },
        ) {
            DateFilterSelectionView(
                onComplete = { showBottomSheet = false },
            )
        }
    }

    Column(modifier = modifier) {
        EmText(
            text = stringResource(Res.string.export),
            modifier = Modifier.padding(start = EmTheme.spacing.lg, top = EmTheme.spacing.lg),
            role = EmTextRole.Display,
        )

        ExportFileTypeSelectionView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EmTheme.spacing.lg, start = EmTheme.spacing.lg, end = EmTheme.spacing.lg),
            selectedExportFileType = exportFileType,
            onExportFileTypeChange = onExportFileTypeChange,
        )

        EmPickerField(
            label = stringResource(Res.string.select_range),
            value = selectedDate,
            onClick = {
                focusManager.clearFocus(force = true)
                showBottomSheet = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EmTheme.spacing.lg, start = EmTheme.spacing.lg, end = EmTheme.spacing.lg),
            leadingIcon = Icons.Default.EditCalendar,
        )

        Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

        SelectedItemView(
            modifier = Modifier
                .clickable { openAccountSelection() }
                .padding(EmTheme.spacing.lg)
                .fillMaxWidth(),
            title = stringResource(Res.string.select_account),
            icon = Icons.Outlined.AccountBalance,
            selectedCount = accountCount,
        )
    }
}
