package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.expense
import com.naveenapps.expensemanager.feature.transaction.resources.income
import com.naveenapps.expensemanager.feature.transaction.resources.refund
import com.naveenapps.expensemanager.feature.transaction.resources.transfer
import org.jetbrains.compose.resources.stringResource

@Composable
fun TransactionTypeSelectionView(
    selectedTransactionType: TransactionType,
    onTransactionTypeChange: ((TransactionType) -> Unit),
    modifier: Modifier = Modifier,
) {
    val types = listOf(
        TransactionType.INCOME,
        TransactionType.EXPENSE,
        TransactionType.TRANSFER,
        TransactionType.REFUND,
    )
    val colors = EmTheme.colors
    EmSegmented(
        // "+ Income", "− Expense" and Transfer with its icon, as on the board (OpenSpec change
        // match-transaction-form-to-board). The signs are the same in every language.
        options = listOf(
            "+ " + stringResource(Res.string.income),
            "\u2212 " + stringResource(Res.string.expense),
            stringResource(Res.string.transfer),
            stringResource(Res.string.refund),
        ),
        selectedIndex = types.indexOf(selectedTransactionType),
        onSelect = { onTransactionTypeChange(types[it]) },
        modifier = modifier,
        icons = listOf(
            null,
            null,
            Icons.Rounded.SwapHoriz,
            Icons.AutoMirrored.Rounded.Undo, // money coming back to the user
        ),
        accents = listOf(colors.income, colors.expense, colors.transfer, colors.refund),
    )
}
