package com.naveenapps.expensemanager.feature.dashboard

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmProgress
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.permission.rememberNotificationPermission
import com.naveenapps.expensemanager.core.model.SetupTask
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_add
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_backup_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_backup_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_bill_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_bill_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_budget_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_budget_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_debt_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_debt_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_done
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_record
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_reminder_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_reminder_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_set
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_transaction_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_transaction_title
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_turn_on
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_widget_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.checklist_widget_title
import com.naveenapps.expensemanager.feature.dashboard.resources.getting_started_hide
import com.naveenapps.expensemanager.feature.dashboard.resources.getting_started_progress
import com.naveenapps.expensemanager.feature.dashboard.resources.getting_started_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Tells the checklist what only the phone knows: whether notifications are allowed and whether
 * the widget is on the home screen. Re-read on every return to Home. Shared since OpenSpec change
 * add-ios-notifications (task 3.1); iOS has no widget yet ([rememberHomeWidget] is null there).
 */
@Composable
internal fun SetupChecklistPhoneState(onAction: (SetupChecklistAction) -> Unit) {
    val permission = rememberNotificationPermission()
    val widget = rememberHomeWidget()
    val notificationsAllowed = permission.isGranted
    LifecycleResumeEffect(notificationsAllowed) {
        onAction(
            SetupChecklistAction.PhoneState(
                notificationsAllowed = notificationsAllowed,
                hasWidget = widget?.isPlaced() == true,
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
    val permission = rememberNotificationPermission()
    val widget = rememberHomeWidget()

    when (state.mode) {
        SetupChecklistMode.LOADING, SetupChecklistMode.HIDDEN -> Unit

        SetupChecklistMode.LEGACY -> legacy()

        SetupChecklistMode.CHECKLIST -> SetupChecklistCard(
            remaining = state.remaining,
            done = state.done,
            onStepClick = { task ->
                onAction(SetupChecklistAction.Tap(task))
                when {
                    task == SetupTask.WIDGET -> widget?.requestPin()

                    task == SetupTask.REMINDER && !permission.isGranted ->
                        if (permission.canShowSystemDialog(notificationPermissionAsks)) {
                            onAction(SetupChecklistAction.PermissionAsked)
                            permission.request { granted -> onAction(SetupChecklistAction.PermissionResult(granted)) }
                        } else {
                            permission.openSettings()
                        }
                }
            },
            onDismiss = { onAction(SetupChecklistAction.Dismiss) },
        )
    }
}

internal data class StepText(val title: StringResource, val hint: StringResource, val action: StringResource)

internal fun SetupTask.text(): StepText = when (this) {
    SetupTask.FIRST_TRANSACTION -> StepText(
        Res.string.checklist_transaction_title,
        Res.string.checklist_transaction_hint,
        Res.string.checklist_add,
    )

    SetupTask.BUDGET -> StepText(Res.string.checklist_budget_title, Res.string.checklist_budget_hint, Res.string.checklist_set)

    SetupTask.BILL -> StepText(Res.string.checklist_bill_title, Res.string.checklist_bill_hint, Res.string.checklist_add)

    SetupTask.DEBT -> StepText(Res.string.checklist_debt_title, Res.string.checklist_debt_hint, Res.string.checklist_record)

    SetupTask.BACKUP -> StepText(
        Res.string.checklist_backup_title,
        Res.string.checklist_backup_hint,
        Res.string.checklist_turn_on,
    )

    SetupTask.REMINDER -> StepText(
        Res.string.checklist_reminder_title,
        Res.string.checklist_reminder_hint,
        Res.string.checklist_turn_on,
    )

    SetupTask.WIDGET -> StepText(Res.string.checklist_widget_title, Res.string.checklist_widget_hint, Res.string.checklist_add)
}

/**
 * One card in the style of the other Home cards: header with progress and close, a progress bar,
 * the steps still to do (the next one with a button), then what's already done.
 */
@Composable
internal fun SetupChecklistCard(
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
            EmText(text = stringResource(Res.string.getting_started_title), role = EmTextRole.CardTitle)
            Spacer(modifier = Modifier.width(EmTheme.spacing.sm))
            EmText(
                text = stringResource(Res.string.getting_started_progress, done.size, total),
                modifier = Modifier.weight(1f),
                role = EmTextRole.Badge,
                color = EmTextColor.Primary,
            )
            EmIconButton(
                icon = Icons.Default.Close,
                contentDescription = stringResource(Res.string.getting_started_hide),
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
        text = stringResource(Res.string.checklist_done, done.size),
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
