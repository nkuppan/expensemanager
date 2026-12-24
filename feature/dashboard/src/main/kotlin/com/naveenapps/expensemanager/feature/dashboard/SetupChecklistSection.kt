package com.naveenapps.expensemanager.feature.dashboard

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.em.EmProgress
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.SetupTask

/**
 * Tells the checklist what only the phone knows: whether notifications are allowed and whether
 * the widget is on the home screen. Re-read on every return to Home.
 */
@Composable
internal fun SetupChecklistPhoneState(onAction: (SetupChecklistAction) -> Unit) {
    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        onAction(
            SetupChecklistAction.PhoneState(
                notificationsAllowed = context.canPostNotifications(),
                hasWidget = context.hasWidget(),
            ),
        )
        onPauseOrDispose { }
    }
}

/**
 * Home's setup checklist after the guided onboarding. [legacy] is drawn instead for people who
 * were onboarded before it.
 */
@Composable
internal fun SetupChecklistSection(
    state: SetupChecklistState,
    notificationPermissionAsks: Int,
    onAction: (SetupChecklistAction) -> Unit,
    legacy: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onAction(SetupChecklistAction.PermissionResult(granted))
    }

    when (state.mode) {
        SetupChecklistMode.LOADING, SetupChecklistMode.HIDDEN -> Unit

        SetupChecklistMode.LEGACY -> legacy()

        SetupChecklistMode.CHECKLIST -> SetupChecklistCard(
            remaining = state.remaining,
            done = state.done,
            onStepClick = { task ->
                onAction(SetupChecklistAction.Tap(task))
                when {
                    task == SetupTask.WIDGET -> context.requestPinWidget()

                    task == SetupTask.REMINDER && !context.canPostNotifications() ->
                        if (activity.canAskForNotifications(notificationPermissionAsks)) {
                            onAction(SetupChecklistAction.PermissionAsked)
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            context.openAppNotificationSettings()
                        }
                }
            },
            onDismiss = { onAction(SetupChecklistAction.Dismiss) },
        )
    }
}

private fun Context.widgetProviders(manager: AppWidgetManager): List<ComponentName> = manager.getInstalledProvidersForPackage(packageName, null).map { it.provider }

private fun Context.hasWidget(): Boolean = runCatching {
    val manager = AppWidgetManager.getInstance(this)
    widgetProviders(manager).any { manager.getAppWidgetIds(it).isNotEmpty() }
}.getOrDefault(false)

private fun Context.requestPinWidget() {
    runCatching {
        val manager = AppWidgetManager.getInstance(this)
        val provider = widgetProviders(manager).firstOrNull() ?: return
        manager.requestPinAppWidget(provider, null, null)
    }
}

private data class StepText(val title: Int, val hint: Int, val action: Int)

private fun SetupTask.text(): StepText = when (this) {
    SetupTask.FIRST_TRANSACTION -> StepText(
        R.string.checklist_transaction_title,
        R.string.checklist_transaction_hint,
        R.string.checklist_add,
    )

    SetupTask.BUDGET -> StepText(R.string.checklist_budget_title, R.string.checklist_budget_hint, R.string.checklist_set)

    SetupTask.BILL -> StepText(R.string.checklist_bill_title, R.string.checklist_bill_hint, R.string.checklist_add)

    SetupTask.DEBT -> StepText(R.string.checklist_debt_title, R.string.checklist_debt_hint, R.string.checklist_record)

    SetupTask.BACKUP -> StepText(
        R.string.checklist_backup_title,
        R.string.checklist_backup_hint,
        R.string.checklist_turn_on,
    )

    SetupTask.REMINDER -> StepText(
        R.string.checklist_reminder_title,
        R.string.checklist_reminder_hint,
        R.string.checklist_turn_on,
    )

    SetupTask.WIDGET -> StepText(R.string.checklist_widget_title, R.string.checklist_widget_hint, R.string.checklist_add)
}

/**
 * One card in the style of the other Home cards: header with progress and close, a progress bar,
 * the steps still to do (the next one with a button), then what's already done.
 */
@Composable
private fun SetupChecklistCard(
    remaining: List<SetupTask>,
    done: List<SetupTask>,
    onStepClick: (SetupTask) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = remaining.size + done.size
    EmCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmText(text = stringResource(R.string.getting_started_title), role = EmTextRole.CardTitle)
            Spacer(modifier = Modifier.width(EmTheme.spacing.sm))
            EmText(
                text = stringResource(R.string.getting_started_progress, done.size, total),
                modifier = Modifier.weight(1f),
                role = EmTextRole.Badge,
                color = EmTextColor.Primary,
            )
            EmIconButton(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.getting_started_hide),
                onClick = onDismiss,
                tint = EmTheme.colors.scheme.onSurfaceVariant,
            )
        }
        EmProgress(
            progress = if (total == 0) 0f else done.size.toFloat() / total,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EmTheme.spacing.lg),
        )
        Spacer(modifier = Modifier.height(EmTheme.spacing.xs))
        remaining.forEachIndexed { index, task ->
            StepRow(
                task = task,
                isNext = index == 0,
                onClick = { onStepClick(task) },
            )
        }
        if (done.isNotEmpty()) DoneSteps(done)
    }
}

@Composable
private fun StepRow(task: SetupTask, isNext: Boolean, onClick: () -> Unit) {
    val text = task.text()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = EmTheme.spacing.lg,
                vertical = EmTheme.spacing.sm + EmTheme.spacing.xxs,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepCircle(isDone = false, isNext = isNext)
        Spacer(modifier = Modifier.width(EmTheme.spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            EmText(text = stringResource(text.title), role = EmTextRole.Label, maxLines = 2)
            Spacer(modifier = Modifier.height(EmTheme.spacing.xxs))
            EmText(
                text = stringResource(text.hint),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
        }
        Spacer(modifier = Modifier.width(EmTheme.spacing.sm))
        if (isNext) {
            EmButton(text = stringResource(text.action), onClick = onClick, size = EmButtonSize.Small)
        } else {
            EmIcon(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                size = EmTheme.icons.md,
                tint = EmTheme.colors.scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DoneSteps(done: List<SetupTask>) {
    Spacer(modifier = Modifier.height(EmTheme.spacing.xs))
    EmDivider()
    EmText(
        text = stringResource(R.string.checklist_done, done.size),
        modifier = Modifier.padding(
            start = EmTheme.spacing.lg,
            end = EmTheme.spacing.lg,
            top = EmTheme.spacing.md,
            bottom = EmTheme.spacing.xs,
        ),
        role = EmTextRole.Overline,
        color = EmTextColor.Supporting,
    )
    done.forEach { task ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = EmTheme.spacing.lg,
                    vertical = EmTheme.spacing.sm + EmTheme.spacing.xxs,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepCircle(isDone = true, isNext = false)
            Spacer(modifier = Modifier.width(EmTheme.spacing.md))
            EmText(
                text = stringResource(task.text().title),
                role = EmTextRole.Label,
                color = EmTextColor.Supporting,
            )
        }
    }
    Spacer(modifier = Modifier.height(EmTheme.spacing.xs))
}

/** An empty ring for a step still to do (stronger for the next one), a filled tick once done. */
@Composable
private fun StepCircle(isDone: Boolean, isNext: Boolean) {
    val scheme = EmTheme.colors.scheme
    val circle = Modifier.size(24.dp)
    Box(
        modifier = if (isDone) {
            circle.background(scheme.primary, EmTheme.shapes.pill)
        } else {
            circle.border(2.dp, if (isNext) scheme.primary else scheme.outline, EmTheme.shapes.pill)
        },
        contentAlignment = Alignment.Center,
    ) {
        if (isDone) {
            EmIcon(
                icon = Icons.Default.Check,
                contentDescription = null,
                size = EmTheme.icons.sm,
                tint = scheme.onPrimary,
            )
        }
    }
}

@EmPreviews
@Composable
private fun SetupChecklistCardPreview() {
    ExpenseManagerPreviewTheme {
        SetupChecklistCard(
            remaining = listOf(SetupTask.BUDGET, SetupTask.BILL, SetupTask.REMINDER),
            done = listOf(SetupTask.FIRST_TRANSACTION),
            onStepClick = {},
            onDismiss = {},
        )
    }
}
