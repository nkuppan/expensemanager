package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.common.utils.toMonth
import com.naveenapps.expensemanager.core.common.utils.toYearInt
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import kotlin.time.Clock

@Composable
@EmPreviews
fun MonthPickerPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        MonthPicker(
            modifier = Modifier
                .wrapContentSize()
                .padding(EmTheme.spacing.lg)
                .background(
                    color = EmTheme.colors.scheme.background,
                    shape = EmTheme.shapes.sm,
                ),
            currentMonth = Clock.System.now().toMonth(),
            currentYear = Clock.System.now().toYearInt(),
            confirmButtonCLicked = { _, _ -> },
            cancelClicked = {},
        )
    }
}
