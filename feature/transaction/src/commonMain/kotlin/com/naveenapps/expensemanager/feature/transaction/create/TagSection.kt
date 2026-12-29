package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmChipVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmSection
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.toTagName
import com.naveenapps.expensemanager.feature.transaction.resources.Res as TransactionRes
import com.naveenapps.expensemanager.feature.transaction.resources.done
import com.naveenapps.expensemanager.feature.transaction.resources.tag_add
import com.naveenapps.expensemanager.feature.transaction.resources.tag_create
import com.naveenapps.expensemanager.feature.transaction.resources.tag_search_or_create
import com.naveenapps.expensemanager.feature.transaction.resources.tags
import com.naveenapps.expensemanager.feature.transaction.resources.tags_not_repeated
import org.jetbrains.compose.resources.stringResource

/**
 * The form's tags: a chip for each one picked, removed with its close icon, and "Add tag", which
 * opens [TagSelectionSheet] (OpenSpec change add-transaction-tags).
 */
@Composable
internal fun TagSection(
    selectedTags: List<Tag>,
    repeats: Boolean,
    onAdd: () -> Unit,
    onRemove: (Tag) -> Unit,
) {
    EmSection(title = stringResource(TransactionRes.string.tags)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
            selectedTags.forEach { tag ->
                EmChip(
                    label = "#${tag.name}",
                    onClick = onAdd,
                    variant = EmChipVariant.Input,
                    onRemove = { onRemove(tag) },
                )
            }
            EmChip(
                label = stringResource(TransactionRes.string.tag_add),
                onClick = onAdd,
                variant = EmChipVariant.Suggestion,
                leadingIcon = Icons.Default.Add,
                filled = true,
            )
        }
        // A repeat rule doesn't store tags, so say it before the user counts on it.
        if (repeats && selectedTags.isNotEmpty()) {
            EmText(
                text = stringResource(TransactionRes.string.tags_not_repeated),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
        }
    }
}

/**
 * Pick any number of tags, or type a new one: the field narrows the list and offers to create what
 * was typed when it isn't a tag yet. Picks apply at once, so Done only closes the sheet.
 */
@Composable
internal fun TagSelectionSheet(
    tags: List<Tag>,
    selectedTags: List<Tag>,
    query: String,
    onAction: (TransactionCreateAction) -> Unit,
) {
    val matching = remember(tags, query) { tags.matching(query) }
    val newName = remember(tags, query) { tags.newTagName(query) }

    EmBottomSheet(
        onDismissRequest = { onAction(TransactionCreateAction.DismissTagSelection) },
        title = stringResource(TransactionRes.string.tags),
        actions = {
            EmButton(
                text = stringResource(TransactionRes.string.done),
                onClick = { onAction(TransactionCreateAction.DismissTagSelection) },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        EmTextField(
            value = query,
            onValueChange = { onAction(TransactionCreateAction.ChangeTagQuery(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(TransactionRes.string.tag_search_or_create),
            leadingIcon = Icons.Outlined.LocalOffer,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                // With nothing typed, Done just closes the keyboard.
                onDone = {
                    if (query.toTagName().isEmpty()) {
                        defaultKeyboardAction(ImeAction.Done)
                    } else {
                        onAction(TransactionCreateAction.SubmitTagQuery)
                    }
                },
            ),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            if (newName != null) {
                EmChip(
                    label = stringResource(TransactionRes.string.tag_create, newName),
                    onClick = { onAction(TransactionCreateAction.SubmitTagQuery) },
                    variant = EmChipVariant.Suggestion,
                    leadingIcon = Icons.Default.Add,
                )
            }
            matching.forEach { tag ->
                EmChip(
                    label = "#${tag.name}",
                    selected = selectedTags.any { it.id == tag.id },
                    onClick = { onAction(TransactionCreateAction.ToggleTag(tag)) },
                )
            }
        }
    }
}

/** The tags whose name contains [query], typed with or without "#"; all of them for a blank one. */
internal fun List<Tag>.matching(query: String): List<Tag> {
    val name = query.toTagName()
    return if (name.isEmpty()) this else filter { it.name.contains(name, ignoreCase = true) }
}

/** The name [query] would create, or null when it's blank or already a tag (ignoring case). */
internal fun List<Tag>.newTagName(query: String): String? = query.toTagName()
    .takeIf { name -> name.isNotEmpty() && none { it.name.equals(name, ignoreCase = true) } }
