package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.components.AttachmentAddTile
import com.naveenapps.expensemanager.core.designsystem.components.AttachmentPickerScreen
import com.naveenapps.expensemanager.core.designsystem.components.AttachmentThumbnail
import com.naveenapps.expensemanager.core.designsystem.components.AttachmentViewer
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountField
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomActionBar
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmChipRow
import com.naveenapps.expensemanager.core.designsystem.em.EmChipVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmDeleteConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmLoading
import com.naveenapps.expensemanager.core.designsystem.em.EmLoadingVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmModalSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmPickerField
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSection
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.a11y_open_calculator
import com.naveenapps.expensemanager.core.designsystem.selection.AccountItem
import com.naveenapps.expensemanager.core.designsystem.selection.AccountItemDefaults
import com.naveenapps.expensemanager.core.designsystem.selection.AccountSelectionScreen
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItem
import com.naveenapps.expensemanager.core.designsystem.selection.CategoryItemDefaults
import com.naveenapps.expensemanager.core.designsystem.selection.CategorySelectionScreen
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.AppDatePickerDialog
import com.naveenapps.expensemanager.core.designsystem.ui.components.AppTimePickerDialog
import com.naveenapps.expensemanager.core.designsystem.ui.utils.displayName
import com.naveenapps.expensemanager.core.designsystem.ui.utils.rememberPlatformImagePicker
import com.naveenapps.expensemanager.core.designsystem.utils.BackHandler
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.domain.usecase.recurring.isOnLaterDay
import com.naveenapps.expensemanager.core.domain.usecase.recurring.occurrenceDate
import com.naveenapps.expensemanager.core.foundation.hourAndMinute
import com.naveenapps.expensemanager.core.foundation.withTime
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.CurrencyPosition
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.ReminderTimeState
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.ai.AiEntryMode
import com.naveenapps.expensemanager.core.settings.display.isDisplay24Hour
import com.naveenapps.expensemanager.core.settings.display.toDisplayDate
import com.naveenapps.expensemanager.core.settings.display.toDisplayTime
import com.naveenapps.expensemanager.feature.transaction.create.receipt.ScanReceiptChip
import com.naveenapps.expensemanager.feature.transaction.create.receipt.SuggestedCategoryRow
import com.naveenapps.expensemanager.feature.transaction.create.receipt.rememberPlatformReceiptScanner
import com.naveenapps.expensemanager.feature.transaction.numberpad.NumberPadDialogView
import com.naveenapps.expensemanager.feature.transaction.resources.Res as TransactionRes
import com.naveenapps.expensemanager.feature.transaction.resources.ai_consent_message
import com.naveenapps.expensemanager.feature.transaction.resources.ai_consent_title
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_edit
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_no_category
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_offline_hint
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_preview
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_title
import com.naveenapps.expensemanager.feature.transaction.resources.ai_draft_use
import com.naveenapps.expensemanager.feature.transaction.resources.ai_enable
import com.naveenapps.expensemanager.feature.transaction.resources.ai_not_now
import com.naveenapps.expensemanager.feature.transaction.resources.ai_suggest_category
import com.naveenapps.expensemanager.feature.transaction.resources.amount
import com.naveenapps.expensemanager.feature.transaction.resources.amount_error_message
import com.naveenapps.expensemanager.feature.transaction.resources.ask_ai
import com.naveenapps.expensemanager.feature.transaction.resources.ask_ai_example
import com.naveenapps.expensemanager.feature.transaction.resources.ask_ai_hint
import com.naveenapps.expensemanager.feature.transaction.resources.ask_ai_send
import com.naveenapps.expensemanager.feature.transaction.resources.attachments
import com.naveenapps.expensemanager.feature.transaction.resources.create_transaction
import com.naveenapps.expensemanager.feature.transaction.resources.delete
import com.naveenapps.expensemanager.feature.transaction.resources.details
import com.naveenapps.expensemanager.feature.transaction.resources.discard
import com.naveenapps.expensemanager.feature.transaction.resources.discard_changes_message
import com.naveenapps.expensemanager.feature.transaction.resources.discard_changes_title
import com.naveenapps.expensemanager.feature.transaction.resources.edit_transaction
import com.naveenapps.expensemanager.feature.transaction.resources.entry_guide_ask_ai
import com.naveenapps.expensemanager.feature.transaction.resources.entry_guide_manual
import com.naveenapps.expensemanager.feature.transaction.resources.entry_guide_message
import com.naveenapps.expensemanager.feature.transaction.resources.entry_guide_title
import com.naveenapps.expensemanager.feature.transaction.resources.expense
import com.naveenapps.expensemanager.feature.transaction.resources.from_account
import com.naveenapps.expensemanager.feature.transaction.resources.income
import com.naveenapps.expensemanager.feature.transaction.resources.keep_editing
import com.naveenapps.expensemanager.feature.transaction.resources.notes
import com.naveenapps.expensemanager.feature.transaction.resources.optional_details
import com.naveenapps.expensemanager.feature.transaction.resources.recurring_edit_series
import com.naveenapps.expensemanager.feature.transaction.resources.recurring_part_of_series
import com.naveenapps.expensemanager.feature.transaction.resources.repeat
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_daily
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_monthly
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_never
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_next
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_planned
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_weekly
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_yearly
import com.naveenapps.expensemanager.feature.transaction.resources.save
import com.naveenapps.expensemanager.feature.transaction.resources.scan_receipt
import com.naveenapps.expensemanager.feature.transaction.resources.select_category
import com.naveenapps.expensemanager.feature.transaction.resources.select_date
import com.naveenapps.expensemanager.feature.transaction.resources.select_time
import com.naveenapps.expensemanager.feature.transaction.resources.to_account
import com.naveenapps.expensemanager.feature.transaction.resources.transaction_type
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The New / edit transaction form, shared by Android and iOS (OpenSpec change
 * make-transaction-form-multiplatform, design D5). [onRequestReview] asks the platform for its
 * in-app review (Android: Play's, through the Activity-scoped ShareRepository). Receipt scanning
 * and attachments show only where the platform has them.
 */
@Composable
fun TransactionCreateRoute(
    onRequestReview: () -> Unit,
    viewModel: TransactionCreateViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { EmSnackbarHostState() }

    ObserveAsEvents(viewModel.event) {
        when (it) {
            TransactionCreateEvent.RequestReview -> onRequestReview()

            is TransactionCreateEvent.ShowMessage -> {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(getString(it.message))
                }
            }
        }
    }

    val attachmentPicker = rememberPlatformImagePicker(
        createCaptureUri = viewModel::createImageCaptureUri,
        onImagePicked = { viewModel.processAction(TransactionCreateAction.AttachmentPicked(it)) },
    )

    val openReceiptScanner = rememberPlatformReceiptScanner(
        onScanned = { viewModel.processAction(TransactionCreateAction.ReceiptScanned(it)) },
        onPreparing = { viewModel.processAction(TransactionCreateAction.ReceiptScannerPreparing) },
        onFailed = { viewModel.processAction(TransactionCreateAction.ReceiptScanFailed) },
    )

    TransactionCreateScreenContent(
        state = state.copy(
            canScanReceipt = state.canScanReceipt && openReceiptScanner != null,
            canAttach = attachmentPicker != null,
        ),
        onAction = viewModel::processAction,
        onCaptureRequested = attachmentPicker?.onCaptureRequested ?: {},
        onGalleryRequested = attachmentPicker?.onGalleryRequested ?: {},
        onScanReceipt = {
            viewModel.processAction(TransactionCreateAction.ReceiptScanRequested)
            openReceiptScanner?.invoke()
        },
        snackbarHostState = snackbarHostState,
    )
}

@Composable
internal fun TransactionCreateScreenContent(
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
    onCaptureRequested: () -> Unit = {},
    onGalleryRequested: () -> Unit = {},
    onScanReceipt: () -> Unit = {},
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    val focusManager = LocalFocusManager.current

    // System back goes through the same path as the top-bar back arrow, so unsaved edits get a
    // "Discard changes?" prompt and attachments added in this session are cleaned up.
    BackHandler { onAction.invoke(TransactionCreateAction.ClosePage) }

    if (state.showAiConsentPrompt) {
        EmConfirm(
            title = stringResource(TransactionRes.string.ai_consent_title),
            message = stringResource(TransactionRes.string.ai_consent_message),
            confirmText = stringResource(TransactionRes.string.ai_enable),
            dismissText = stringResource(TransactionRes.string.ai_not_now),
            onConfirm = { onAction.invoke(TransactionCreateAction.AcceptAiConsent) },
            onDismiss = { onAction.invoke(TransactionCreateAction.DismissAiConsentPrompt) },
        )
    } else if (state.aiDraft != null) {
        // Mandatory preview: the sentence never writes money into the form without confirmation.
        val draft = state.aiDraft
        EmConfirm(
            title = stringResource(TransactionRes.string.ai_draft_title),
            message = buildString {
                append(
                    stringResource(
                        TransactionRes.string.ai_draft_preview,
                        stringResource(if (draft.type == com.naveenapps.expensemanager.core.model.TransactionType.INCOME) TransactionRes.string.income else TransactionRes.string.expense),
                        "${state.currency.symbol}${draft.amount}",
                        draft.category?.displayName()
                            ?: stringResource(TransactionRes.string.ai_draft_no_category),
                    ),
                )
                if (state.aiDraftIsOffline) {
                    append('\n')
                    append(stringResource(TransactionRes.string.ai_draft_offline_hint))
                }
            },
            confirmText = stringResource(TransactionRes.string.ai_draft_use),
            dismissText = stringResource(TransactionRes.string.ai_draft_edit),
            onConfirm = { onAction.invoke(TransactionCreateAction.ApplyAiDraft) },
            onDismiss = { onAction.invoke(TransactionCreateAction.DismissAiDraft) },
        )
    } else if (state.showDiscardDialog) {
        EmConfirm(
            title = stringResource(TransactionRes.string.discard_changes_title),
            message = stringResource(TransactionRes.string.discard_changes_message),
            confirmText = stringResource(TransactionRes.string.discard),
            onConfirm = { onAction.invoke(TransactionCreateAction.ConfirmDiscard) },
            onDismiss = { onAction.invoke(TransactionCreateAction.DismissDiscardDialog) },
            dismissText = stringResource(TransactionRes.string.keep_editing),
            destructive = true,
        )
    } else if (state.showDeleteDialog) {
        EmDeleteConfirm(
            onConfirm = { onAction.invoke(TransactionCreateAction.Delete) },
            onDismiss = { onAction.invoke(TransactionCreateAction.DismissDeleteDialog) },
        )
    } else if (state.showEntryGuide) {
        EntryGuideView(onAction)
    } else if (state.showNumberPad) {
        NumberPadDialogView(
            initialAmount = state.numberPadInitialAmount,
            onConfirm = { amount ->
                onAction.invoke(TransactionCreateAction.SetNumberPadValue(amount))
            },
            // Scan receipt and the recent quick picks, one chip row over the result (asked
            // 15 Dec in the canvas, OpenSpec change match-transaction-form-to-board).
            header = if (state.quickPicks.isEmpty() && !state.canScanReceipt) {
                null
            } else {
                {
                    QuickPickRow(
                        picks = state.quickPicks,
                        onPick = { onAction.invoke(TransactionCreateAction.ApplyQuickPick(it)) },
                        contentPadding = PaddingValues(horizontal = EmTheme.spacing.lg),
                        showCaption = false,
                        categoryIcons = true,
                        leadingChip = if (state.canScanReceipt) {
                            {
                                ScanReceiptChip(
                                    isReading = state.isReadingReceipt,
                                    onClick = onScanReceipt,
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            },
            currencySymbol = state.currency.symbol,
            symbolAfterAmount = state.currency.position == CurrencyPosition.SUFFIX,
        )
    } else if (state.showCategorySelection) {
        CategorySelectionView(state, onAction)
    } else if (state.showAccountSelection) {
        AccountSelectionView(state, onAction)
    } else if (state.showAttachmentPicker) {
        AttachmentPickerView(onAction, onCaptureRequested, onGalleryRequested)
    } else if (state.showAskAiSheet) {
        AskAiView(state, onAction)
    }

    state.viewingAttachmentIndex?.let { index ->
        AttachmentViewer(
            imagePaths = state.attachments,
            initialIndex = index,
            onDismiss = { onAction.invoke(TransactionCreateAction.CloseAttachmentViewer) },
        )
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Close,
                onNavigationClick = {
                    onAction.invoke(TransactionCreateAction.ClosePage)
                },
                title = if (state.showDeleteButton) {
                    stringResource(TransactionRes.string.edit_transaction)
                } else {
                    stringResource(TransactionRes.string.create_transaction)
                },
                actions = {
                    // Only a new transaction can be filled from a receipt (OpenSpec change
                    // move-transaction-form-scan-and-quick-picks).
                    if (state.canScanReceipt) {
                        if (state.isReadingReceipt) {
                            EmLoading(
                                modifier = Modifier.padding(EmTheme.spacing.md),
                                variant = EmLoadingVariant.Inline,
                            )
                        } else {
                            EmIconButton(
                                icon = Icons.Outlined.DocumentScanner,
                                contentDescription = stringResource(TransactionRes.string.scan_receipt),
                                onClick = {
                                    focusManager.clearFocus(force = true)
                                    onScanReceipt()
                                },
                            )
                        }
                    }
                    if (state.showDeleteButton) {
                        EmIconButton(
                            icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(TransactionRes.string.delete),
                            onClick = { onAction.invoke(TransactionCreateAction.ShowDeleteDialog) },
                        )
                    }
                },
            )
        },
        bottomBar = {
            EmBottomActionBar(
                primaryText = stringResource(TransactionRes.string.save),
                onPrimaryClick = { onAction.invoke(TransactionCreateAction.Save) },
                primaryIcon = Icons.Default.Done,
            )
        },
    ) { innerPadding ->
        TransactionCreateScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            state = state,
            onAction = onAction,
            onScanReceipt = onScanReceipt,
        )
    }
}

@Composable
private fun AttachmentPickerView(
    onAction: (TransactionCreateAction) -> Unit,
    onCaptureRequested: () -> Unit,
    onGalleryRequested: () -> Unit,
) {
    EmModalSheet(
        onDismissRequest = {
            onAction.invoke(TransactionCreateAction.DismissAttachmentPicker)
        },
    ) {
        AttachmentPickerScreen(
            onTakePhoto = {
                onAction.invoke(TransactionCreateAction.DismissAttachmentPicker)
                onCaptureRequested()
            },
            onChooseFromGallery = {
                onAction.invoke(TransactionCreateAction.DismissAttachmentPicker)
                onGalleryRequested()
            },
        )
    }
}

@Composable
private fun AccountSelectionView(
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
) {
    EmModalSheet(
        onDismissRequest = {
            onAction.invoke(TransactionCreateAction.DismissAccountSelection)
        },
    ) {
        AccountSelectionScreen(
            accounts = state.accounts,
            selectedAccount = when (state.accountSelection) {
                AccountSelection.FROM_ACCOUNT -> state.selectedFromAccount
                AccountSelection.TO_ACCOUNT -> state.selectedToAccount
            },
            createNewCallback = {
                onAction.invoke(TransactionCreateAction.OpenAccountCreate(null))
            },
            onItemSelection = {
                onAction.invoke(TransactionCreateAction.SelectAccount(it))
            },
        )
    }
}

/** First-open guide: lets AI and manual users choose their path once, without blocking either. */
@Composable
private fun EntryGuideView(onAction: (TransactionCreateAction) -> Unit) {
    EmModalSheet(
        onDismissRequest = { onAction.invoke(TransactionCreateAction.DismissEntryGuide) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        ) {
            EmText(
                text = stringResource(TransactionRes.string.entry_guide_title),
                role = EmTextRole.ItemTitle,
            )
            EmText(
                text = stringResource(TransactionRes.string.entry_guide_message),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
            EmButton(
                text = stringResource(TransactionRes.string.entry_guide_ask_ai),
                onClick = { onAction.invoke(TransactionCreateAction.SelectEntryMode(AiEntryMode.AI)) },
                modifier = Modifier.fillMaxWidth(),
            )
            EmButton(
                text = stringResource(TransactionRes.string.entry_guide_manual),
                onClick = { onAction.invoke(TransactionCreateAction.SelectEntryMode(AiEntryMode.MANUAL)) },
                modifier = Modifier.fillMaxWidth(),
                variant = EmButtonVariant.Secondary,
            )
        }
    }
}

/** Natural-language quick add. The user confirms the preview before any field is written. */
@Composable
private fun AskAiView(
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
) {
    EmModalSheet(
        onDismissRequest = { onAction.invoke(TransactionCreateAction.DismissAskAiSheet) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        ) {
            EmText(
                text = stringResource(TransactionRes.string.ask_ai),
                role = EmTextRole.ItemTitle,
            )
            EmTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.askAiText,
                onValueChange = { onAction.invoke(TransactionCreateAction.SetAskAiText(it)) },
                label = stringResource(TransactionRes.string.ask_ai),
                placeholder = stringResource(TransactionRes.string.ask_ai_hint),
                singleLine = false,
                maxLines = 3,
                filled = true,
            )
            EmButton(
                text = stringResource(TransactionRes.string.ask_ai_send),
                onClick = { onAction.invoke(TransactionCreateAction.SubmitAskAiText) },
                enabled = state.askAiText.isNotBlank(),
                loading = state.isParsingAiDraft,
            )
        }
    }
}

@Composable
private fun CategorySelectionView(
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
) {
    EmModalSheet(
        onDismissRequest = {
            onAction.invoke(TransactionCreateAction.DismissCategorySelection)
        },
    ) {
        CategorySelectionScreen(
            categories = state.categories,
            selectedCategory = state.selectedCategory,
            createNewCallback = {
                onAction.invoke(TransactionCreateAction.OpenCategoryCreate(null))
            },
            onItemSelection = {
                onAction.invoke(TransactionCreateAction.SelectCategory(it))
            },
        )
    }
}

@Composable
private fun TransactionCreateScreen(
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
    modifier: Modifier = Modifier,
    onScanReceipt: () -> Unit = {},
) {
    if (state.showDateSelection) {
        AppDatePickerDialog(
            selectedDate = state.dateTime,
            onDateSelected = {
                onAction.invoke(TransactionCreateAction.SelectDate(it))
            },
            onDismiss = {
                onAction.invoke(TransactionCreateAction.DismissDateSelection)
            },
        )
    }

    if (state.showTimeSelection) {
        val reminder = state.dateTime.toTime()
        AppTimePickerDialog(
            reminderTimeState = Triple(reminder.hour, reminder.minute, isDisplay24Hour()),
            onTimeSelected = {
                val reminderTimeState = ReminderTimeState(it.first, it.second, it.third)
                onAction.invoke(
                    TransactionCreateAction.SelectDate(
                        state.dateTime.toTime(reminderTimeState),
                    ),
                )
            },
            onDismiss = {
                onAction.invoke(TransactionCreateAction.DismissDateSelection)
            },
        )
    }

    TransactionCreateContent(
        modifier = modifier,
        state = state,
        onAction = onAction,
        onScanReceipt = onScanReceipt,
    )
}

@Composable
private fun TransactionCreateContent(
    modifier: Modifier,
    state: TransactionCreateState,
    onAction: (TransactionCreateAction) -> Unit,
    onScanReceipt: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.padding(horizontal = EmTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
    ) {
        // Part of a recurring series: a highlighted card first (OpenSpec change match-transaction-form-to-board).
        state.recurringRuleId?.let {
            EmCard(
                modifier = Modifier.padding(top = EmTheme.spacing.xs),
                variant = EmCardVariant.Highlight,
            ) {
                EmSettingItem(
                    icon = Icons.Outlined.EventRepeat,
                    title = stringResource(TransactionRes.string.recurring_part_of_series),
                    supporting = stringResource(TransactionRes.string.recurring_edit_series),
                    onClick = { onAction.invoke(TransactionCreateAction.OpenRecurringSeries) },
                )
            }
        }

        // Frequent entries first, each with its category's icon: one tap fills the form.
        if (state.quickPicks.isNotEmpty()) {
            QuickPickRow(
                modifier = Modifier.padding(top = EmTheme.spacing.sm),
                showCaption = false,
                categoryIcons = true,
                picks = state.quickPicks,
                onPick = {
                    focusManager.clearFocus(force = true)
                    onAction.invoke(TransactionCreateAction.ApplyQuickPick(it))
                },
            )
        }

        EmSection(
            title = stringResource(TransactionRes.string.transaction_type),
            modifier = if (state.quickPicks.isEmpty()) Modifier.padding(top = EmTheme.spacing.sm) else Modifier,
        ) {
            TransactionTypeSelectionView(
                modifier = Modifier.fillMaxWidth(),
                selectedTransactionType = state.transactionType,
                onTransactionTypeChange = {
                    onAction.invoke(TransactionCreateAction.ChangeTransactionType(it))
                },
            )
        }

        EmSection(title = stringResource(TransactionRes.string.details)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                EmAmountField(
                    currencySymbol = state.currency.symbol,
                    symbolAfterAmount = state.currency.position == CurrencyPosition.SUFFIX,
                    large = true,
                    filled = true,
                    value = state.amount.value,
                    onValueChange = { state.amount.onValueChange?.invoke(it) },
                    label = stringResource(TransactionRes.string.amount),
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.amount.valueError,
                    errorMessage = stringResource(TransactionRes.string.amount_error_message),
                    trailing = {
                        EmIconButton(
                            icon = Icons.Outlined.Calculate,
                            contentDescription = stringResource(Res.string.a11y_open_calculator),
                            onClick = { onAction.invoke(TransactionCreateAction.ShowNumberPad) },
                        )
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                ) {
                    EmPickerField(
                        label = stringResource(TransactionRes.string.select_date),
                        value = state.dateTime.toDisplayDate(),
                        onClick = {
                            focusManager.clearFocus(force = true)
                            onAction.invoke(TransactionCreateAction.ShowDateSelection)
                        },
                        modifier = Modifier.weight(1f),
                        leadingIcon = Icons.Outlined.EditCalendar,
                        filled = true,
                    )
                    EmPickerField(
                        label = stringResource(TransactionRes.string.select_time),
                        value = state.dateTime.toDisplayTime(),
                        onClick = {
                            onAction.invoke(TransactionCreateAction.ShowTimeSelection)
                        },
                        modifier = Modifier.weight(1f),
                        leadingIcon = Icons.Outlined.AccessTime,
                        filled = true,
                    )
                }

                EmTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.notes.value,
                    singleLine = false,
                    maxLines = 3,
                    leadingIcon = Icons.AutoMirrored.Filled.Notes,
                    filled = true,
                    placeholder = stringResource(TransactionRes.string.optional_details),
                    label = stringResource(TransactionRes.string.notes),
                    onValueChange = {
                        state.notes.onValueChange?.invoke(it)
                    },
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus(force = true)
                        },
                    ),
                )
            }
        }

        // Repeat: its title, the chips and the next-copy line in one card, under Details (asked
        // 15 Dec in the canvas, OpenSpec change match-transaction-form-to-board).
        if (state.canRepeat) {
            EmCard(modifier = Modifier.padding(top = EmTheme.spacing.md)) {
                Column(
                    modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                ) {
                    EmText(
                        text = stringResource(TransactionRes.string.repeat),
                        role = EmTextRole.Overline,
                        color = EmTextColor.Supporting,
                    )
                    RepeatSelector(
                        selected = state.repeat,
                        startDate = state.dateTime,
                        onSelect = { onAction.invoke(TransactionCreateAction.SelectRepeat(it)) },
                    )
                }
            }
        }

        // Category — only for non-transfer
        AnimatedVisibility(
            visible = state.transactionType != TransactionType.TRANSFER,
            enter = fadeIn(tween(200)) + expandVertically(tween(250)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
        ) {
            EmSection(title = stringResource(TransactionRes.string.select_category)) {
                Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
                    CategoryItem(
                        name = state.selectedCategory.displayName(),
                        icon = state.selectedCategory.storedIcon.name,
                        iconBackgroundColor = state.selectedCategory.storedIcon.backgroundColor,
                        customImagePath = state.selectedCategory.storedIcon.customImagePath,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            focusManager.clearFocus(force = true)
                            onAction.invoke(TransactionCreateAction.ShowCategorySelection)
                        },
                        trailingContent = {
                            CategoryItemDefaults.ChevronTrailing()
                        },
                    )
                    EmChip(
                        label = stringResource(TransactionRes.string.ai_suggest_category),
                        onClick = { onAction.invoke(TransactionCreateAction.RequestAiCategorySuggestion) },
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        variant = EmChipVariant.Suggestion,
                        loading = state.isSuggestingCategory,
                    )
                    EmChip(
                        label = stringResource(TransactionRes.string.ask_ai),
                        onClick = { onAction.invoke(TransactionCreateAction.ShowAskAiSheet) },
                        leadingIcon = Icons.Outlined.QuestionAnswer,
                        variant = EmChipVariant.Suggestion,
                        filled = state.highlightAskAi,
                    )
                    if (state.highlightAskAi) {
                        EmText(
                            text = stringResource(TransactionRes.string.ask_ai_example),
                            role = EmTextRole.Supporting,
                            color = EmTextColor.Primary,
                        )
                    }
                    if (state.aiCategorySuggestions.isNotEmpty()) {
                        SuggestedCategoryRow(
                            categories = state.aiCategorySuggestions,
                            selected = state.selectedCategory,
                            onSelect = {
                                onAction.invoke(TransactionCreateAction.ApplyAiCategorySuggestion(it))
                            },
                        )
                    } else if (state.suggestedCategories.isNotEmpty()) {
                        SuggestedCategoryRow(
                            categories = state.suggestedCategories,
                            selected = state.selectedCategory,
                            onSelect = { onAction.invoke(TransactionCreateAction.SelectCategory(it)) },
                        )
                    }
                }
            }
        }

        EmSection(
            title = stringResource(
                if (state.transactionType == TransactionType.INCOME) {
                    TransactionRes.string.to_account
                } else {
                    TransactionRes.string.from_account
                },
            ),
        ) {
            AccountItem(
                name = state.selectedFromAccount.name,
                icon = state.selectedFromAccount.storedIcon.name,
                iconBackgroundColor = state.selectedFromAccount.storedIcon.backgroundColor,
                subtitle = state.selectedFromAccount.amount.amountString,
                customImagePath = state.selectedFromAccount.storedIcon.customImagePath,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    focusManager.clearFocus(force = true)
                    onAction.invoke(
                        TransactionCreateAction.ShowAccountSelection(AccountSelection.FROM_ACCOUNT),
                    )
                },
                trailingContent = {
                    AccountItemDefaults.ChevronTrailing()
                },
            )
        }

        // To Account — only for transfer
        AnimatedVisibility(
            visible = state.transactionType == TransactionType.TRANSFER,
            enter = fadeIn(tween(200)) + expandVertically(tween(250)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
        ) {
            EmSection(title = stringResource(TransactionRes.string.to_account)) {
                AccountItem(
                    name = state.selectedToAccount.name,
                    icon = state.selectedToAccount.storedIcon.name,
                    iconBackgroundColor = state.selectedToAccount.storedIcon.backgroundColor,
                    subtitle = state.selectedToAccount.amount.amountString,
                    customImagePath = state.selectedToAccount.storedIcon.customImagePath,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        focusManager.clearFocus(force = true)
                        onAction.invoke(
                            TransactionCreateAction.ShowAccountSelection(AccountSelection.TO_ACCOUNT),
                        )
                    },
                    trailingContent = {
                        AccountItemDefaults.ChevronTrailing()
                    },
                )
            }
        }

        if (state.canAttach) {
            EmSection(title = stringResource(TransactionRes.string.attachments)) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = EmTheme.spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                ) {
                    itemsIndexed(state.attachments, key = { _, path -> path }) { index, path ->
                        AttachmentThumbnail(
                            imagePath = path,
                            onRemove = {
                                onAction.invoke(TransactionCreateAction.RemoveAttachment(path))
                            },
                            onClick = {
                                focusManager.clearFocus(force = true)
                                onAction.invoke(TransactionCreateAction.ViewAttachment(index))
                            },
                        )
                    }
                    item {
                        AttachmentAddTile(
                            onClick = {
                                focusManager.clearFocus(force = true)
                                onAction.invoke(TransactionCreateAction.ShowAttachmentPicker)
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
    }
}

/**
 * "Doesn't repeat" plus the four frequencies as chips on one scrolling line, so the choice is
 * one tap and always visible without taking several rows. Once one is picked, the line below says when the next copy will be logged.
 */
@Composable
private fun RepeatSelector(
    selected: RecurringFrequency?,
    startDate: Instant,
    onSelect: (RecurringFrequency?) -> Unit,
) {
    val options = listOf(
        null to TransactionRes.string.repeat_never,
        RecurringFrequency.DAILY to TransactionRes.string.repeat_daily,
        RecurringFrequency.WEEKLY to TransactionRes.string.repeat_weekly,
        RecurringFrequency.MONTHLY to TransactionRes.string.repeat_monthly,
        RecurringFrequency.YEARLY to TransactionRes.string.repeat_yearly,
    )
    Column {
        EmChipRow {
            options.forEach { (frequency, label) ->
                EmChip(
                    label = stringResource(label),
                    selected = selected == frequency,
                    onClick = { onSelect(frequency) },
                    filled = true,
                    leadingIcon = when {
                        selected != frequency -> null
                        frequency == null -> Icons.Default.Check
                        else -> Icons.Outlined.Repeat
                    },
                )
            }
        }
        if (selected != null) {
            // Dated on a later day: only the plan is saved, and the first entry is added then.
            val planned = remember(startDate) { isOnLaterDay(startDate) }
            val next = remember(selected, startDate) { occurrenceDate(startDate, selected, 1) }
            EmText(
                text = if (planned) {
                    stringResource(TransactionRes.string.repeat_planned, startDate.toDisplayDate())
                } else {
                    stringResource(TransactionRes.string.repeat_next, next.toDisplayDate())
                },
                modifier = Modifier.padding(top = EmTheme.spacing.xs, start = EmTheme.spacing.xs),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
        }
    }
}

fun Instant.toTime(): ReminderTimeState {
    val (hours, minutes) = hourAndMinute()
    return ReminderTimeState(
        hour = hours,
        minute = minutes,
        is24Hour = false,
    )
}

/** Same day at the picked hour and minute; seconds are kept, as before. */
fun Instant.toTime(reminderTimeState: ReminderTimeState): Instant = withTime(reminderTimeState.hour, reminderTimeState.minute, resetSeconds = false)

internal fun getTransactionState(
    amountField: TextFieldValue<String>,
    transactionType: TransactionType,
): TransactionCreateState = TransactionCreateState(
    amount = amountField,
    currency = Currency(symbol = "$", name = ""),
    dateTime = Clock.System.now(),
    notes = amountField,
    selectedCategory = Category(
        id = "1",
        name = "Shopping",
        type = CategoryType.EXPENSE,
        StoredIcon(
            name = "account_balance_wallet",
            backgroundColor = "#000000",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
    ),
    selectedFromAccount = AccountUiModel(
        id = "1",
        name = "Shopping",
        type = AccountType.REGULAR,
        storedIcon = StoredIcon(
            name = "account_balance_wallet",
            backgroundColor = "#000000",
        ),
        amountTone = AmountTone.NEGATIVE,
        amount = Amount(0.0, "$ 0.00"),
    ),
    selectedToAccount = AccountUiModel(
        id = "1",
        name = "Shopping",
        type = AccountType.REGULAR,
        storedIcon = StoredIcon(
            name = "account_balance_wallet",
            backgroundColor = "#000000",
        ),
        amountTone = AmountTone.POSITIVE,
        amount = Amount(0.0, "$ 0.00"),
    ),
    accounts = emptyList(),
    categories = emptyList(),
    showDeleteButton = true,
    showDeleteDialog = false,
    showCategorySelection = false,
    showAccountSelection = false,
    showNumberPad = false,
    transactionType = transactionType,
    accountSelection = AccountSelection.FROM_ACCOUNT,
    showTimeSelection = false,
    showDateSelection = false,
)
