package com.naveenapps.expensemanager.feature.export

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.ExportFileType

@Stable
data class ExportState(
    val isLoading: Boolean,
    val selectedDateRange: DateRangeType,
    // The period's dates ("November 2026"); blank for all time, which the screen shows as "All".
    val selectedDateRangeDescription: String,
    val selectedAccounts: List<AccountUiModel>,
    val fileType: ExportFileType,
    val isAllAccountSelected: Boolean,
    val showAccountSelection: Boolean,
)
