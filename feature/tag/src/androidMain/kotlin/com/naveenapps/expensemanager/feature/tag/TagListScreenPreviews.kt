package com.naveenapps.expensemanager.feature.tag

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TagUsage
import kotlin.time.Clock

private fun tag(name: String) = Tag(id = name, name = name, createdOn = Clock.System.now(), updatedOn = Clock.System.now())

@EmPreviews
@Composable
private fun TagListPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TagListScreenContent(
            state = TagListState(
                tags = listOf(TagUsage(tag("Goa trip"), 12), TagUsage(tag("Office"), 1), TagUsage(tag("Wedding"), 0)),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@EmPreviews
@Composable
private fun TagListEmptyPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TagListScreenContent(state = TagListState(isLoading = false), onAction = {})
    }
}
