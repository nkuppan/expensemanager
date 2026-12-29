package com.naveenapps.expensemanager.feature.tag

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardPosition
import com.naveenapps.expensemanager.core.designsystem.em.EmDeleteConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyAction
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyState
import com.naveenapps.expensemanager.core.designsystem.em.EmFab
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmListItem
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.TagUsage
import com.naveenapps.expensemanager.feature.tag.resources.Res as TagRes
import com.naveenapps.expensemanager.feature.tag.resources.cancel
import com.naveenapps.expensemanager.feature.tag.resources.save
import com.naveenapps.expensemanager.feature.tag.resources.tag_add
import com.naveenapps.expensemanager.feature.tag.resources.tag_delete
import com.naveenapps.expensemanager.feature.tag.resources.tag_delete_message
import com.naveenapps.expensemanager.feature.tag.resources.tag_empty_message
import com.naveenapps.expensemanager.feature.tag.resources.tag_empty_title
import com.naveenapps.expensemanager.feature.tag.resources.tag_name
import com.naveenapps.expensemanager.feature.tag.resources.tag_name_taken
import com.naveenapps.expensemanager.feature.tag.resources.tag_rename
import com.naveenapps.expensemanager.feature.tag.resources.tag_transaction_count
import com.naveenapps.expensemanager.feature.tag.resources.tags
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TagListScreen(viewModel: TagListViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.event) { event ->
        when (event) {
            is TagListEvent.ShowMessage -> coroutineScope.launch {
                snackbarHostState.showSnackbar(getString(event.message))
            }
        }
    }

    TagListScreenContent(
        state = state,
        onAction = viewModel::processAction,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun TagListScreenContent(
    state: TagListState,
    onAction: (TagListAction) -> Unit,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    state.editor?.let { TagEditorSheet(editor = it, onAction = onAction) }

    state.deleting?.let { tag ->
        EmDeleteConfirm(
            onConfirm = { onAction(TagListAction.ConfirmDelete) },
            onDismiss = { onAction(TagListAction.DismissDelete) },
            message = stringResource(TagRes.string.tag_delete_message, tag.name),
        )
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction(TagListAction.ClosePage) },
                title = stringResource(TagRes.string.tags),
            )
        },
        floatingActionButton = {
            if (state.tags.isNotEmpty()) {
                EmFab(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(TagRes.string.tag_add),
                    onClick = { onAction(TagListAction.AddTag) },
                )
            }
        },
    ) { innerPadding ->
        when {
            state.isLoading -> Unit

            state.tags.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                EmEmptyState(
                    icon = Icons.Outlined.LocalOffer,
                    title = stringResource(TagRes.string.tag_empty_title),
                    body = stringResource(TagRes.string.tag_empty_message),
                    action = EmEmptyAction(stringResource(TagRes.string.tag_add)) { onAction(TagListAction.AddTag) },
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = EmTheme.spacing.lg,
                    end = EmTheme.spacing.lg,
                    top = EmTheme.spacing.sm,
                    bottom = 88.dp, // clear the FAB
                ),
            ) {
                itemsIndexed(state.tags, key = { _, usage -> usage.tag.id }) { index, usage ->
                    EmCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = EmTheme.spacing.xxs),
                        position = EmCardPosition.of(index, state.tags),
                    ) {
                        TagRow(usage = usage, onAction = onAction)
                    }
                }
            }
        }
    }
}

/** A tap renames; the bin asks before deleting. */
@Composable
private fun TagRow(usage: TagUsage, onAction: (TagListAction) -> Unit) {
    EmListItem(
        title = usage.tag.name,
        supporting = pluralStringResource(
            TagRes.plurals.tag_transaction_count,
            usage.transactionCount,
            usage.transactionCount,
        ),
        leading = { EmIconTile(icon = Icons.Outlined.LocalOffer) },
        trailing = {
            EmIconButton(
                icon = Icons.Outlined.Delete,
                contentDescription = stringResource(TagRes.string.tag_delete, usage.tag.name),
                onClick = { onAction(TagListAction.AskDelete(usage.tag)) },
            )
        },
        onClick = { onAction(TagListAction.RenameTag(usage.tag)) },
    )
}

@Composable
private fun TagEditorSheet(editor: TagEditor, onAction: (TagListAction) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    EmBottomSheet(
        onDismissRequest = { onAction(TagListAction.DismissEditor) },
        title = stringResource(if (editor.tag == null) TagRes.string.tag_add else TagRes.string.tag_rename),
        actions = {
            EmButton(
                text = stringResource(TagRes.string.cancel),
                onClick = { onAction(TagListAction.DismissEditor) },
                variant = EmButtonVariant.Secondary,
                modifier = Modifier.weight(1f),
            )
            EmButton(
                text = stringResource(TagRes.string.save),
                onClick = { onAction(TagListAction.SaveTag) },
                enabled = editor.canSave,
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        EmTextField(
            value = editor.name,
            onValueChange = { onAction(TagListAction.ChangeName(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            label = stringResource(TagRes.string.tag_name),
            isError = editor.isNameTaken,
            supportingText = if (editor.isNameTaken) stringResource(TagRes.string.tag_name_taken) else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onAction(TagListAction.SaveTag) }),
        )
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }
}
