package com.naveenapps.expensemanager.feature.account.create

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.components.IconAndColorComponent
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountField
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomActionBar
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmDeleteConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSection
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.em.emColorOf
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.ok
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.core.designsystem.ui.utils.rememberPlatformImagePicker
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.feature.account.resources.Res as AccountRes
import com.naveenapps.expensemanager.feature.account.resources.account_delete_last_message
import com.naveenapps.expensemanager.feature.account.resources.account_delete_last_title
import com.naveenapps.expensemanager.feature.account.resources.account_delete_message_no_transactions
import com.naveenapps.expensemanager.feature.account.resources.account_delete_message_with_transactions
import com.naveenapps.expensemanager.feature.account.resources.account_name
import com.naveenapps.expensemanager.feature.account.resources.account_name_error
import com.naveenapps.expensemanager.feature.account.resources.account_type
import com.naveenapps.expensemanager.feature.account.resources.appearance
import com.naveenapps.expensemanager.feature.account.resources.available_balance
import com.naveenapps.expensemanager.feature.account.resources.create_account
import com.naveenapps.expensemanager.feature.account.resources.credit_limit
import com.naveenapps.expensemanager.feature.account.resources.credit_limit_error
import com.naveenapps.expensemanager.feature.account.resources.current_balance
import com.naveenapps.expensemanager.feature.account.resources.current_balance_error
import com.naveenapps.expensemanager.feature.account.resources.delete
import com.naveenapps.expensemanager.feature.account.resources.details
import com.naveenapps.expensemanager.feature.account.resources.edit_account
import com.naveenapps.expensemanager.feature.account.resources.error_delete_failed
import com.naveenapps.expensemanager.feature.account.resources.error_save_failed
import com.naveenapps.expensemanager.feature.account.resources.save
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountCreateScreen(
    viewModel: AccountCreateViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.errorMessage) { error ->
        coroutineScope.launch {
            val message = getString(
                when (error) {
                    AccountCreateError.SAVE_FAILED -> AccountRes.string.error_save_failed
                    AccountCreateError.DELETE_FAILED -> AccountRes.string.error_delete_failed
                },
            )
            snackbarHostState.showSnackbar(message)
        }
    }

    val imagePicker = rememberPlatformImagePicker(
        createCaptureUri = viewModel::createImageCaptureUri,
        onImagePicked = { viewModel.processAction(AccountCreateAction.ImagePicked(it)) },
    )

    AccountCreateScaffoldView(
        state = state,
        onAction = viewModel::processAction,
        onCaptureRequested = imagePicker?.onCaptureRequested,
        onGalleryRequested = imagePicker?.onGalleryRequested,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun AccountCreateScaffoldView(
    state: AccountCreateState,
    onAction: (AccountCreateAction) -> Unit,
    onCaptureRequested: (() -> Unit)? = null,
    onGalleryRequested: (() -> Unit)? = null,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    if (state.showDeleteDialog) {
        val impact = state.deleteImpact
        if (impact?.isLastAccount == true) {
            EmConfirm(
                title = stringResource(AccountRes.string.account_delete_last_title),
                message = stringResource(AccountRes.string.account_delete_last_message),
                confirmText = stringResource(Res.string.ok),
                onConfirm = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
                onDismiss = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
            )
        } else {
            EmDeleteConfirm(
                onConfirm = { onAction.invoke(AccountCreateAction.Delete) },
                onDismiss = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
                message = when {
                    impact == null -> null

                    impact.transactionCount > 0 -> pluralStringResource(
                        AccountRes.plurals.account_delete_message_with_transactions,
                        impact.transactionCount,
                        impact.transactionCount,
                    )

                    else -> stringResource(AccountRes.string.account_delete_message_no_transactions)
                },
            )
        }
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(AccountCreateAction.ClosePage)
                },
                title = if (state.showDeleteButton) {
                    stringResource(AccountRes.string.edit_account)
                } else {
                    stringResource(AccountRes.string.create_account)
                },
                actions = {
                    if (state.showDeleteButton) {
                        EmIconButton(
                            icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(AccountRes.string.delete),
                            onClick = { onAction.invoke(AccountCreateAction.ShowDeleteDialog) },
                            tint = EmTheme.colors.scheme.error,
                        )
                    }
                },
            )
        },
        bottomBar = {
            EmBottomActionBar(
                primaryText = stringResource(AccountRes.string.save),
                onPrimaryClick = { onAction.invoke(AccountCreateAction.Save) },
                primaryIcon = Icons.Default.Done,
            )
        },
    ) { innerPadding ->
        AccountCreateScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            name = state.name,
            amount = state.amount,
            type = state.type,
            color = state.color,
            icon = state.icon,
            creditLimit = state.creditLimit,
            totalAmount = state.totalAmount,
            totalAmountTone = state.totalAmountTone,
            customImagePath = state.customImagePath,
            onCaptureRequested = onCaptureRequested,
            onGalleryRequested = onGalleryRequested,
            onRemoveImage = { onAction.invoke(AccountCreateAction.RemoveImage) },
        )
    }
}

@Composable
private fun AccountCreateScreen(
    modifier: Modifier = Modifier,
    name: TextFieldValue<String>,
    amount: TextFieldValue<String>,
    type: TextFieldValue<AccountType>,
    color: TextFieldValue<String>,
    icon: TextFieldValue<String>,
    creditLimit: TextFieldValue<String>,
    totalAmount: String,
    totalAmountTone: AmountTone,
    customImagePath: String? = null,
    onCaptureRequested: (() -> Unit)? = null,
    onGalleryRequested: (() -> Unit)? = null,
    onRemoveImage: () -> Unit = {},
) {
    Column(
        modifier = modifier.padding(horizontal = EmTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
    ) {
        EmSection(
            title = stringResource(AccountRes.string.account_type),
            modifier = Modifier.padding(top = EmTheme.spacing.sm),
        ) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    AccountTypeSelectionView(
                        modifier = Modifier.fillMaxWidth(),
                        selectedAccountType = type.value,
                        onAccountTypeChange = type.onValueChange!!,
                    )
                }
            }
        }

        // Details
        EmSection(title = stringResource(AccountRes.string.details)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
                ) {
                    EmTextField(
                        value = name.value,
                        onValueChange = { name.onValueChange?.invoke(it) },
                        label = stringResource(AccountRes.string.account_name),
                        modifier = Modifier.fillMaxWidth(),
                        isError = name.valueError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        supportingText = if (name.valueError) stringResource(AccountRes.string.account_name_error) else null,
                        selectAllOnFocus = true,
                    )
                    BalanceSectionContent(
                        amount = amount,
                        type = type,
                        creditLimit = creditLimit,
                        totalAmount = totalAmount,
                        totalAmountTone = totalAmountTone,
                    )
                }
            }
        }

        EmSection(title = stringResource(AccountRes.string.appearance)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    IconAndColorComponent(
                        modifier = Modifier.fillMaxWidth(),
                        selectedColor = color.value,
                        selectedIcon = icon.value,
                        onColorSelection = color.onValueChange,
                        onIconSelection = icon.onValueChange,
                        customImagePath = customImagePath,
                        onCaptureRequested = onCaptureRequested,
                        onGalleryRequested = onGalleryRequested,
                        onRemoveImage = onRemoveImage,
                    )
                }
            }
        }

        // FAB clearance
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun ColumnScope.BalanceSectionContent(
    amount: TextFieldValue<String>,
    type: TextFieldValue<AccountType>,
    creditLimit: TextFieldValue<String>,
    totalAmount: String,
    totalAmountTone: AmountTone,
) {
    EmAmountField(
        value = amount.value,
        onValueChange = { amount.onValueChange?.invoke(it) },
        label = stringResource(AccountRes.string.current_balance),
        modifier = Modifier.fillMaxWidth(),
        isError = amount.valueError,
        errorMessage = stringResource(AccountRes.string.current_balance_error),
        imeAction = ImeAction.Next,
    )

    // Credit limit — only for credit accounts
    AnimatedVisibility(
        visible = type.value == AccountType.CREDIT,
        enter = fadeIn(tween(200)) + expandVertically(tween(250)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
    ) {
        EmAmountField(
            value = creditLimit.value,
            onValueChange = { creditLimit.onValueChange?.invoke(it) },
            label = stringResource(AccountRes.string.credit_limit),
            modifier = Modifier.fillMaxWidth(),
            isError = creditLimit.valueError,
            errorMessage = stringResource(AccountRes.string.credit_limit_error),
            imeAction = ImeAction.Done,
        )
    }

    // Available balance summary
    AnimatedVisibility(
        visible = totalAmount.isNotBlank(),
        enter = fadeIn(tween(200)) + expandVertically(tween(250)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EmTheme.spacing.md)
                .clip(EmTheme.shapes.md)
                .background(emColorOf(totalAmountTone).tint()),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmIcon(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    size = EmTheme.icons.md,
                    tint = emColorOf(totalAmountTone),
                )
                Spacer(modifier = Modifier.width(EmTheme.spacing.md))
                EmText(
                    text = stringResource(AccountRes.string.available_balance),
                    modifier = Modifier.weight(1f),
                )
                EmText(
                    text = totalAmount,
                    role = EmTextRole.SectionTitle,
                    color = emColorOf(totalAmountTone),
                )
            }
        }
    }
}
