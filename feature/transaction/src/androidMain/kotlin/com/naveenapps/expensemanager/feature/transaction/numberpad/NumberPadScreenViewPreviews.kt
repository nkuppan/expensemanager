package com.naveenapps.expensemanager.feature.transaction.numberpad

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.transaction.resources.clear

@EmPreviews
@Composable
fun NumberPadScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        NumberPadScreenView(
            modifier = Modifier.wrapContentHeight(),
            value = "8,064",
            amountString = "5697+2367",
            {},
            {},
            {},
            {},
        )
    }
}

@EmPreviews
@Composable
fun NumberPadScreenDialogPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        NumberPadDialog(
            onConfirm = {},
            onChange = {},
            clear = {},
            calculatedAmount = "8,064",
            calculatedAmountString = "5697+2367",
        )
    }
}
