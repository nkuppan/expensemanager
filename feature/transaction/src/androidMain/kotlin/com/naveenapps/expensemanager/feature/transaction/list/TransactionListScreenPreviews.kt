package com.naveenapps.expensemanager.feature.transaction.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.common.utils.fromCompleteDate
import com.naveenapps.expensemanager.core.common.utils.toCompleteDateWithDate
import com.naveenapps.expensemanager.core.common.utils.toDate
import com.naveenapps.expensemanager.core.common.utils.toDay
import com.naveenapps.expensemanager.core.common.utils.toMonthYear
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountField
import com.naveenapps.expensemanager.core.designsystem.em.EmBadge
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyState
import com.naveenapps.expensemanager.core.designsystem.em.EmFab
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmLoading
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSearchField
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarDuration
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarResult
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.emColorOf
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.a11y_back
import com.naveenapps.expensemanager.core.designsystem.resources.ic_no_transaction
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.TransactionItem
import com.naveenapps.expensemanager.core.designsystem.ui.utils.categoryDisplayName
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TransactionGroup
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.TransactionUiItem
import com.naveenapps.expensemanager.feature.filter.FilterView
import com.naveenapps.expensemanager.feature.transaction.resources.Res as TransactionRes
import com.naveenapps.expensemanager.feature.transaction.resources.add_transaction
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_active
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_apply
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_at_least
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_between
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_help
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_max
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_min
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_range_error
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_title
import com.naveenapps.expensemanager.feature.transaction.resources.amount_filter_up_to
import com.naveenapps.expensemanager.feature.transaction.resources.clear
import com.naveenapps.expensemanager.feature.transaction.resources.debt_row_borrowed
import com.naveenapps.expensemanager.feature.transaction.resources.debt_row_lent
import com.naveenapps.expensemanager.feature.transaction.resources.debt_row_paid
import com.naveenapps.expensemanager.feature.transaction.resources.debt_row_received
import com.naveenapps.expensemanager.feature.transaction.resources.no_matching_transactions
import com.naveenapps.expensemanager.feature.transaction.resources.no_transactions_available
import com.naveenapps.expensemanager.feature.transaction.resources.no_transactions_in_amount_range
import com.naveenapps.expensemanager.feature.transaction.resources.recurring_transactions
import com.naveenapps.expensemanager.feature.transaction.resources.search_all_time
import com.naveenapps.expensemanager.feature.transaction.resources.search_earned
import com.naveenapps.expensemanager.feature.transaction.resources.search_result_count
import com.naveenapps.expensemanager.feature.transaction.resources.search_spent
import com.naveenapps.expensemanager.feature.transaction.resources.search_transactions_hint
import com.naveenapps.expensemanager.feature.transaction.resources.transaction_deleted
import com.naveenapps.expensemanager.feature.transaction.resources.undo
import kotlin.time.Clock
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Preview
@Composable
fun TransactionListItemEmptyStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreen(
            state = TransactionListState(emptyList()),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@EmPreviews
@Composable
fun TransactionListItemSuccessStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreenContent(
            state = TransactionListState(DUMMY_DATA.convertGroupToTransactionListItems()),
            showBackNavigationIcon = true,
            onAction = {},
        )
    }
}

@EmPreviews
@Composable
fun TransactionListAmountFilterPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreenContent(
            state = TransactionListState(
                transactionListItem = DUMMY_DATA.convertGroupToTransactionListItems(),
                amountFilter = AmountFilterLabel(min = "₹100.00", max = "₹500.00"),
            ),
            showBackNavigationIcon = true,
            onAction = {},
        )
    }
}
