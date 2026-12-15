package com.naveenapps.expensemanager.feature.onboarding.flow

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.common.utils.isDisplay24Hour
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmPageIndicator
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmIntroTypography
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.AppTimePickerDialog
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.feature.country.CountryCurrencySelectionBottomSheet
import com.naveenapps.expensemanager.feature.country.CountrySelectionEvent
import com.naveenapps.expensemanager.feature.onboarding.R
import org.koin.compose.viewmodel.koinViewModel

private const val LINK_PLACEHOLDER = "%1\$s"

/** Room for the Back and Skip buttons, so the dots stay centred when one is missing. */
private const val SIDE_BUTTON_WIDTH = 80

/**
 * The guided first run: three introduction pages, goals, setup and the notification question,
 * then Home. The earlier single setup screen is still in [com.naveenapps.expensemanager.feature.onboarding.OnboardingScreen].
 */
@Composable
fun OnboardingFlowScreen(
    shareRepository: ShareRepository? = null,
    viewModel: OnboardingFlowViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.processAction(
            OnboardingFlowAction.Start(
                canAskForNotifications = context.canAskForNotifications(),
                notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled(),
                canAddWidget = context.canAddWidget(),
            ),
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.processAction(OnboardingFlowAction.PermissionResult(granted, isDisplay24Hour()))
    }

    EmIntroTypography {
        OnboardingFlowContent(
            state = state,
            onAction = viewModel::processAction,
            onAllowNotifications = {
                viewModel.processAction(OnboardingFlowAction.AllowNotifications)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onOpenPrivacy = {
                viewModel.processAction(OnboardingFlowAction.PrivacyOpened)
                shareRepository?.openPrivacy()
            },
        )
    }
}

private fun Context.canAskForNotifications(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
    PackageManager.PERMISSION_GRANTED

/** The launcher can pin a widget and the app's widget isn't on the home screen yet. */
private fun Context.canAddWidget(): Boolean = runCatching {
    val manager = AppWidgetManager.getInstance(this)
    val providers: List<ComponentName> = manager.getInstalledProvidersForPackage(packageName, null).map { it.provider }
    manager.isRequestPinAppWidgetSupported &&
        providers.isNotEmpty() &&
        providers.all { manager.getAppWidgetIds(it).isEmpty() }
}.getOrDefault(false)

@Composable
private fun OnboardingFlowContent(
    state: OnboardingFlowState,
    onAction: (OnboardingFlowAction) -> Unit,
    onAllowNotifications: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    val step = state.step ?: return

    BackHandler(enabled = step != OnboardingStep.WELCOME) { onAction(OnboardingFlowAction.Back) }

    if (state.showCurrencySelection) {
        CountryCurrencySelectionBottomSheet(
            onEvent = { event ->
                when (event) {
                    CountrySelectionEvent.Dismiss -> onAction(OnboardingFlowAction.DismissCurrencySelection)

                    is CountrySelectionEvent.CountrySelected -> {
                        onAction(OnboardingFlowAction.SelectCurrency(event.country))
                        onAction(OnboardingFlowAction.DismissCurrencySelection)
                    }
                }
            },
        )
    }

    if (state.showTimePicker) {
        AppTimePickerDialog(
            reminderTimeState = Triple(state.reminderHour, state.reminderMinute, isDisplay24Hour()),
            onTimeSelected = { onAction(OnboardingFlowAction.SelectReminderTime(it.first, it.second)) },
            onDismiss = { onAction(OnboardingFlowAction.DismissTimePicker) },
        )
    }

    EmScaffold(
        bottomBar = {
            FlowBottomBar(
                step = step,
                onAction = onAction,
                onAllowNotifications = onAllowNotifications,
                onOpenPrivacy = onOpenPrivacy,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            FlowTopRow(state = state, step = step, onAction = onAction)
            AnimatedContent(
                targetState = step,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally { direction * it / 4 } + fadeIn()) togetherWith fadeOut()
                },
                label = "onboarding step",
            ) { shown ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.md),
                ) {
                    when (shown) {
                        OnboardingStep.WELCOME -> WelcomePage(state.samples)
                        OnboardingStep.HELP -> HelpPage(state.samples)
                        OnboardingStep.BENEFITS -> BenefitsPage(state.samples.symbol)
                        OnboardingStep.GOALS -> GoalsPage(state.goals, onAction)
                        OnboardingStep.SETUP -> SetupPage(state, onAction)
                        OnboardingStep.NOTIFICATIONS -> NotificationsPage(state, onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowTopRow(
    state: OnboardingFlowState,
    step: OnboardingStep,
    onAction: (OnboardingFlowAction) -> Unit,
) {
    val index = state.steps.indexOf(step)
    val canSkip = step != OnboardingStep.SETUP && step != OnboardingStep.NOTIFICATIONS
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = EmTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.widthIn(min = SIDE_BUTTON_WIDTH.dp), contentAlignment = Alignment.CenterStart) {
            if (step != OnboardingStep.WELCOME) {
                EmButton(
                    text = stringResource(R.string.flow_back),
                    onClick = { onAction(OnboardingFlowAction.Back) },
                    variant = EmButtonVariant.Tertiary,
                )
            }
        }
        EmPageIndicator(
            count = state.steps.size,
            current = index,
            contentDescription = stringResource(R.string.flow_step_of, index + 1, state.steps.size),
        )
        Box(modifier = Modifier.widthIn(min = SIDE_BUTTON_WIDTH.dp), contentAlignment = Alignment.CenterEnd) {
            if (canSkip) {
                EmButton(
                    text = stringResource(R.string.flow_skip),
                    onClick = { onAction(OnboardingFlowAction.Skip) },
                    variant = EmButtonVariant.Tertiary,
                )
            }
        }
    }
}

@Composable
private fun FlowBottomBar(
    step: OnboardingStep,
    onAction: (OnboardingFlowAction) -> Unit,
    onAllowNotifications: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
    ) {
        val isNotifications = step == OnboardingStep.NOTIFICATIONS
        EmButton(
            text = stringResource(
                when (step) {
                    OnboardingStep.WELCOME, OnboardingStep.HELP -> R.string.flow_next
                    OnboardingStep.BENEFITS -> R.string.flow_benefits_action
                    OnboardingStep.GOALS, OnboardingStep.SETUP -> R.string.flow_continue
                    OnboardingStep.NOTIFICATIONS -> R.string.flow_notify_allow
                },
            ),
            onClick = {
                if (isNotifications) onAllowNotifications() else onAction(OnboardingFlowAction.Next)
            },
            size = EmButtonSize.Large,
        )
        if (isNotifications) {
            EmButton(
                text = stringResource(R.string.flow_skip),
                onClick = { onAction(OnboardingFlowAction.SkipNotifications) },
                variant = EmButtonVariant.Tertiary,
            )
        }
        if (step == OnboardingStep.WELCOME) PrivacyText(onOpenPrivacy)
    }
}

@Composable
private fun PrivacyText(onOpenPrivacy: () -> Unit) {
    // A %1$s placeholder rather than an <annotation> span, which proved unreliable after an
    // in-app language switch (see the earlier setup screen).
    val template = stringResource(R.string.flow_privacy)
    val linkText = stringResource(R.string.privacy_policy_link)
    val linkColor = EmTheme.colors.scheme.primary
    val linkWeight = EmTheme.type.label.fontWeight
    EmText(
        text = buildAnnotatedString {
            val index = template.indexOf(LINK_PLACEHOLDER)
            if (index >= 0) {
                append(template.substring(0, index))
                val start = length
                append(linkText)
                val end = length
                append(template.substring(index + LINK_PLACEHOLDER.length))
                addLink(
                    url = LinkAnnotation.Url(
                        url = "",
                        linkInteractionListener = { onOpenPrivacy() },
                        styles = TextLinkStyles(style = SpanStyle(color = linkColor, fontWeight = linkWeight)),
                    ),
                    start = start,
                    end = end,
                )
            } else {
                append(template)
            }
        },
        role = EmTextRole.Supporting,
        color = EmTextColor.Supporting,
        textAlign = TextAlign.Center,
    )
}
