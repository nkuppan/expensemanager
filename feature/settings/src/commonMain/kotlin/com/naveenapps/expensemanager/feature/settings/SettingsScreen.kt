package com.naveenapps.expensemanager.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNotifications
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ScreenshotMonitor
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmConfirm
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSection
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingTrailing
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.core.settings.display.toDisplayDate
import com.naveenapps.expensemanager.core.settings.display.toDisplayTime
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import com.naveenapps.expensemanager.feature.about.aboutUsTitle
import com.naveenapps.expensemanager.feature.language.LanguageDialogView
import com.naveenapps.expensemanager.feature.language.displayTitle
import com.naveenapps.expensemanager.feature.language.languageSettingTitle
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.app_lock
import com.naveenapps.expensemanager.feature.settings.resources.app_lock_message
import com.naveenapps.expensemanager.feature.settings.resources.backup_and_restore
import com.naveenapps.expensemanager.feature.settings.resources.block_screenshots
import com.naveenapps.expensemanager.feature.settings.resources.block_screenshots_message
import com.naveenapps.expensemanager.feature.settings.resources.currency
import com.naveenapps.expensemanager.feature.settings.resources.date_format
import com.naveenapps.expensemanager.feature.settings.resources.debts_setting
import com.naveenapps.expensemanager.feature.settings.resources.debts_setting_message
import com.naveenapps.expensemanager.feature.settings.resources.demo_data
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_confirm_action
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_confirm_message
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_confirm_title
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_loading
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_message
import com.naveenapps.expensemanager.feature.settings.resources.developer
import com.naveenapps.expensemanager.feature.settings.resources.export
import com.naveenapps.expensemanager.feature.settings.resources.general
import com.naveenapps.expensemanager.feature.settings.resources.hide_in_app_switcher
import com.naveenapps.expensemanager.feature.settings.resources.hide_in_app_switcher_message
import com.naveenapps.expensemanager.feature.settings.resources.more
import com.naveenapps.expensemanager.feature.settings.resources.preferences
import com.naveenapps.expensemanager.feature.settings.resources.preferences_message
import com.naveenapps.expensemanager.feature.settings.resources.rate_us
import com.naveenapps.expensemanager.feature.settings.resources.recurring_transactions_setting
import com.naveenapps.expensemanager.feature.settings.resources.reminders
import com.naveenapps.expensemanager.feature.settings.resources.security
import com.naveenapps.expensemanager.feature.settings.resources.settings
import com.naveenapps.expensemanager.feature.settings.resources.share_app
import com.naveenapps.expensemanager.feature.settings.resources.share_app_text
import com.naveenapps.expensemanager.feature.settings.resources.system_default
import com.naveenapps.expensemanager.feature.settings.resources.tags_setting
import com.naveenapps.expensemanager.feature.settings.resources.tags_setting_message
import com.naveenapps.expensemanager.feature.settings.resources.theme
import com.naveenapps.expensemanager.feature.settings.resources.time_format
import com.naveenapps.expensemanager.feature.settings.resources.time_format_12_hour
import com.naveenapps.expensemanager.feature.settings.resources.time_format_24_hour
import com.naveenapps.expensemanager.feature.settings.resources.your_data
import com.naveenapps.expensemanager.feature.theme.ThemeDialogView
import com.naveenapps.expensemanager.feature.theme.displayTitle
import kotlin.time.Clock
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    shareRepository: ShareRepository,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val shareApp = rememberShareApp()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(messageResId: StringResource) {
        scope.launch { snackbarHostState.showSnackbar(getString(messageResId)) }
    }

    ObserveAsEvents(viewModel.event) {
        when (it) {
            SettingEvent.RateUs -> {
                shareRepository.openRateUs()
            }

            SettingEvent.ShareApp -> {
                shareApp()
            }

            is SettingEvent.ShowMessage -> {
                showMessage(it.messageResId)
            }
        }
    }

    SettingsScreenScaffoldView(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::processAction,
    )
}

@Composable
internal fun SettingsScreenScaffoldView(
    state: SettingState,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
    onAction: (SettingAction) -> Unit,
) {
    if (state.showDemoDataConfirmation) {
        EmConfirm(
            title = stringResource(Res.string.demo_data_confirm_title),
            message = stringResource(Res.string.demo_data_confirm_message),
            confirmText = stringResource(Res.string.demo_data_confirm_action),
            onConfirm = { onAction.invoke(SettingAction.ConfirmDemoData) },
            onDismiss = { onAction.invoke(SettingAction.DismissDemoData) },
        )
    }

    if (state.showThemeSelection) {
        ThemeDialogView {
            onAction.invoke(SettingAction.DismissThemeSelection)
        }
    }

    if (state.showLanguageSelection) {
        LanguageDialogView {
            onAction.invoke(SettingAction.DismissLanguageSelection)
        }
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(SettingAction.ClosePage)
                },
                title = stringResource(Res.string.settings),
            )
        },
    ) { innerPadding ->
        SettingsScreenContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EmTheme.spacing.lg),
            state = state,
            onAction = onAction,
        )
    }
}

@Composable
private fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    state: SettingState,
    onAction: (SettingAction) -> Unit,
) {
    val openSystemLanguageSettings = rememberOpenSystemLanguageSettings()
    // Four short groups. Values sit at the end of the row and only toggles keep a one-line
    // explanation; everything set once and forgotten lives in Preferences.
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(0.dp))

        EmSection(title = stringResource(Res.string.general)) {
            EmCard {
                EmSettingItem(
                    icon = Icons.Outlined.Palette,
                    title = stringResource(Res.string.theme),
                    trailing = EmSettingTrailing.valueOrChevron(
                        if (state.theme != null) {
                            state.theme.displayTitle()
                        } else {
                            stringResource(Res.string.system_default)
                        },
                    ),
                    onClick = { onAction.invoke(SettingAction.ShowThemeSelection) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.Language,
                    title = languageSettingTitle(),
                    trailing = EmSettingTrailing.valueOrChevron(
                        if (state.locale != null) {
                            state.locale.displayTitle()
                        } else {
                            stringResource(Res.string.system_default)
                        },
                    ),
                    onClick = {
                        // iOS sets an app's language in the Settings app, not in a dialog here.
                        openSystemLanguageSettings?.invoke() ?: onAction.invoke(SettingAction.ShowLanguageSelection)
                    },
                )
                EmDivider()
                DateAndTimeFormatItems(state = state, onAction = onAction)
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.Payments,
                    title = stringResource(Res.string.currency),
                    trailing = EmSettingTrailing.valueOrChevron(state.currency.symbol),
                    onClick = { onAction.invoke(SettingAction.OpenCurrencyEdit) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.EditNotifications,
                    title = stringResource(Res.string.reminders),
                    onClick = { onAction.invoke(SettingAction.OpenNotification) },
                )
            }
        }

        EmSection(title = stringResource(Res.string.your_data)) {
            EmCard {
                EmSettingItem(
                    icon = Icons.Outlined.Backup,
                    title = stringResource(Res.string.backup_and_restore),
                    onClick = { onAction.invoke(SettingAction.OpenBackup) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.Upload,
                    title = stringResource(Res.string.export),
                    onClick = { onAction.invoke(SettingAction.OpenExport) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.EventRepeat,
                    title = stringResource(Res.string.recurring_transactions_setting),
                    onClick = { onAction.invoke(SettingAction.OpenRecurringTransactions) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.People,
                    title = stringResource(Res.string.debts_setting),
                    supporting = stringResource(Res.string.debts_setting_message),
                    onClick = { onAction.invoke(SettingAction.OpenDebts) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.LocalOffer,
                    title = stringResource(Res.string.tags_setting),
                    supporting = stringResource(Res.string.tags_setting_message),
                    onClick = { onAction.invoke(SettingAction.OpenTags) },
                )
            }
        }

        EmSection(title = stringResource(Res.string.security)) {
            EmCard {
                EmSettingItem(
                    icon = Icons.Outlined.Lock,
                    title = stringResource(Res.string.app_lock),
                    supporting = stringResource(Res.string.app_lock_message),
                    trailing = EmSettingTrailing.Toggle(state.isAppLockEnabled, { onAction.invoke(SettingAction.ToggleAppLock) }),
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.ScreenshotMonitor,
                    title = stringResource(if (canBlockScreenshots) Res.string.block_screenshots else Res.string.hide_in_app_switcher),
                    supporting = stringResource(
                        if (canBlockScreenshots) Res.string.block_screenshots_message else Res.string.hide_in_app_switcher_message,
                    ),
                    trailing = EmSettingTrailing.Toggle(state.isScreenshotBlocked, { onAction.invoke(SettingAction.ToggleScreenshotBlock) }),
                )
            }
        }

        EmSection(title = stringResource(Res.string.more)) {
            EmCard {
                EmSettingItem(
                    icon = Icons.Outlined.Tune,
                    title = stringResource(Res.string.preferences),
                    supporting = stringResource(Res.string.preferences_message),
                    onClick = { onAction.invoke(SettingAction.OpenAdvancedSettings) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.RateReview,
                    title = stringResource(Res.string.rate_us),
                    onClick = { onAction.invoke(SettingAction.OpenRateUs) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.Share,
                    title = stringResource(Res.string.share_app),
                    onClick = { onAction.invoke(SettingAction.ShareApp) },
                )
                EmDivider()
                EmSettingItem(
                    icon = Icons.Outlined.Info,
                    title = aboutUsTitle(),
                    onClick = { onAction.invoke(SettingAction.OpenAboutUs) },
                )
            }
        }

        // Developer — debug builds only (no DemoDataRepository is bound in release).
        if (state.isDemoDataAvailable) {
            EmSection(title = stringResource(Res.string.developer)) {
                EmCard {
                    EmSettingItem(
                        icon = Icons.Outlined.BugReport,
                        title = stringResource(Res.string.demo_data),
                        supporting = stringResource(if (state.isDemoDataLoading) Res.string.demo_data_loading else Res.string.demo_data_message),
                        onClick = { onAction.invoke(SettingAction.LoadDemoData) },
                        enabled = !state.isDemoDataLoading,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
    }
}

/**
 * Settings → Date format and Time format. Each option is shown as an example (today's date, the
 * current time), so the list needs no translating and month names follow the app's language.
 */
@Composable
private fun DateAndTimeFormatItems(
    state: SettingState,
    onAction: (SettingAction) -> Unit,
) {
    val now = remember { Clock.System.now() }
    val dateOptions = DateFormatType.entries
    SelectionSettingItem(
        label = stringResource(Res.string.date_format),
        selectedValue = now.toDisplayDate(state.dateFormat),
        icon = Icons.Outlined.CalendarMonth,
        items = dateOptions.map { now.toDisplayDate(it) },
        onItemSelected = { index -> onAction.invoke(SettingAction.SelectDateFormat(dateOptions[index])) },
    )
    EmDivider()
    val timeOptions = TimeFormatType.entries
    val timeLabels = timeOptions.map { format ->
        val name = when (format) {
            TimeFormatType.SYSTEM -> stringResource(Res.string.system_default)
            TimeFormatType.TWELVE_HOUR -> stringResource(Res.string.time_format_12_hour)
            TimeFormatType.TWENTY_FOUR_HOUR -> stringResource(Res.string.time_format_24_hour)
        }
        "$name (${now.toDisplayTime(format)})"
    }
    SelectionSettingItem(
        label = stringResource(Res.string.time_format),
        selectedValue = timeLabels[timeOptions.indexOf(state.timeFormat)],
        icon = Icons.Outlined.Schedule,
        items = timeLabels,
        onItemSelected = { index -> onAction.invoke(SettingAction.SelectTimeFormat(timeOptions[index])) },
    )
}
