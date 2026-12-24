package com.naveenapps.expensemanager.feature.account.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.feature.account.resources.Res
import com.naveenapps.expensemanager.feature.account.resources.bank_account
import com.naveenapps.expensemanager.feature.account.resources.credit
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountTypeSelectionView(
    selectedAccountType: AccountType,
    onAccountTypeChange: ((AccountType) -> Unit),
    modifier: Modifier = Modifier,
) {
    val types = listOf(AccountType.REGULAR, AccountType.CREDIT)
    EmSegmented(
        options = listOf(stringResource(Res.string.bank_account), stringResource(Res.string.credit)),
        selectedIndex = types.indexOf(selectedAccountType),
        onSelect = { onAccountTypeChange(types[it]) },
        modifier = modifier,
        icons = listOf(Icons.Rounded.AccountBalance, Icons.Rounded.CreditCard),
    )
}
