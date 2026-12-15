package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.expense
import com.naveenapps.expensemanager.feature.transaction.resources.income
import com.naveenapps.expensemanager.feature.transaction.resources.transfer
import org.jetbrains.compose.resources.stringResource

@Composable
fun TransactionTypeSelectionView(
    selectedTransactionType: TransactionType,
    onTransactionTypeChange: ((TransactionType) -> Unit),
    modifier: Modifier = Modifier,
) {
    val types = listOf(TransactionType.INCOME, TransactionType.EXPENSE, TransactionType.TRANSFER)
    val colors = EmTheme.colors
    EmSegmented(
        options = listOf(
            stringResource(Res.string.income),
            stringResource(Res.string.expense),
            stringResource(Res.string.transfer),
        ),
        selectedIndex = types.indexOf(selectedTransactionType),
        onSelect = { onTransactionTypeChange(types[it]) },
        modifier = modifier,
        icons = listOf(
            Icons.AutoMirrored.Rounded.TrendingUp,
            Icons.AutoMirrored.Rounded.TrendingDown,
            Icons.Rounded.SwapHoriz,
        ),
        accents = listOf(colors.income, colors.expense, colors.transfer),
    )
}
