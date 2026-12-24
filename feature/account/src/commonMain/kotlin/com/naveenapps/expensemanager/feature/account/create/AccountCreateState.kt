package com.naveenapps.expensemanager.feature.account.create

import com.naveenapps.expensemanager.core.model.AccountDeleteImpact
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.TextFieldValue

data class AccountCreateState(
    val name: TextFieldValue<String>,
    val type: TextFieldValue<AccountType>,
    val color: TextFieldValue<String>,
    val icon: TextFieldValue<String>,
    val creditLimit: TextFieldValue<String>,
    val amount: TextFieldValue<String>,
    val currency: Currency,
    val totalAmount: String,
    val totalAmountTone: AmountTone,
    val showDeleteButton: Boolean,
    val showDeleteDialog: Boolean,
    val customImagePath: String? = null,
    // Loaded when the delete dialog opens; null if it couldn't be determined.
    val deleteImpact: AccountDeleteImpact? = null,
)
