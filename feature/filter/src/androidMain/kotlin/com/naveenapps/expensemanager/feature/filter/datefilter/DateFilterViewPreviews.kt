package com.naveenapps.expensemanager.feature.filter.datefilter

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.TextFieldValue
import kotlin.time.Clock

@Preview
@Composable
fun FilterNormalViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        val dateRange = TextFieldValue(DateRangeType.THIS_MONTH, false, {})
        val dateFilter = TextFieldValue(Clock.System.now(), false, {})
        FilterTypesAndViewContent(
            state = DateFilterState(
                dateFilterType = DateFilterType.FROM_DATE,
                showCustomRangeSelection = true,
                showDateFilter = false,
                dateRangeTypeList = DateRangeType.entries.map {
                    DateRangeModel(
                        type = it,
                        dateRanges = listOf(Clock.System.now().toEpochMilliseconds(), Clock.System.now().toEpochMilliseconds()),
                    )
                },
                dateRangeType = dateRange,
                fromDate = dateFilter,
                toDate = dateFilter,
            ),
            onAction = {},
        )
    }
}
