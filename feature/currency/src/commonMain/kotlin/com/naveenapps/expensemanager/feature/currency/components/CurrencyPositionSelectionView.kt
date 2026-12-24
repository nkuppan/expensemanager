package com.naveenapps.expensemanager.feature.currency.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.CurrencyPosition
import com.naveenapps.expensemanager.feature.currency.resources.Res
import com.naveenapps.expensemanager.feature.currency.resources.prefix_amount
import com.naveenapps.expensemanager.feature.currency.resources.suffix_amount
import org.jetbrains.compose.resources.stringResource

@Composable
fun TextFormatSelectionView(
    selectedCurrencyPositionType: CurrencyPosition,
    currency: String,
    onCurrencyPositionTypeChange: ((CurrencyPosition) -> Unit),
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
    ) {
        EmChip(
            label = stringResource(Res.string.prefix_amount, currency),
            selected = selectedCurrencyPositionType == CurrencyPosition.PREFIX,
            onClick = {
                onCurrencyPositionTypeChange.invoke(CurrencyPosition.PREFIX)
            },
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .weight(1f),
        )
        EmChip(
            label = stringResource(Res.string.suffix_amount, currency),
            selected = selectedCurrencyPositionType == CurrencyPosition.SUFFIX,
            onClick = {
                onCurrencyPositionTypeChange.invoke(CurrencyPosition.SUFFIX)
            },
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .weight(1f),
        )
    }
}
