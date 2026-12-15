package com.naveenapps.expensemanager.core.designsystem.gallery

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

// The galleries are shared code; their previews use @EmPreviews, which is Android-only
// (OpenSpec change move-designsystem-components-to-common, design D2).

@EmPreviews
@Composable
internal fun ComponentGalleryPreview() {
    ExpenseManagerPreviewTheme(padding = EmTheme.spacing.xxs) {
        ComponentGallery()
    }
}

@EmPreviews
@Composable
internal fun TokenGalleryPreview() {
    ExpenseManagerPreviewTheme(padding = EmTheme.spacing.xxs) {
        TokenGallery()
    }
}
