package com.naveenapps.expensemanager.feature.account

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.feature.account.resources.Res
import com.naveenapps.expensemanager.feature.account.resources.accounts
import com.naveenapps.expensemanager.feature.account.resources.no_account_available_short
import com.naveenapps.expensemanager.feature.account.resources.save
import org.jetbrains.compose.resources.stringResource

/** Texts other screens (Home, onboarding, budgets) show from this module's strings. */
@Composable
fun accountsTitle(): String = stringResource(Res.string.accounts)

@Composable
fun noAccountAvailableShortTitle(): String = stringResource(Res.string.no_account_available_short)

@Composable
fun accountSaveTitle(): String = stringResource(Res.string.save)
