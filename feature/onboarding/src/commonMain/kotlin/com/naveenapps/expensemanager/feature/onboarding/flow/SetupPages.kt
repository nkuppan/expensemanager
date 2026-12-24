package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCheckbox
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmListItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingTrailing
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.toDisplayValue
import com.naveenapps.expensemanager.core.settings.display.displayTimeOf
import com.naveenapps.expensemanager.feature.onboarding.resources.Res
import com.naveenapps.expensemanager.feature.onboarding.resources.create_new
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goal_backup
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goal_bills
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goal_budget
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goal_debts
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goal_track
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goals_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_goals_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_change
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_time
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_setup_accounts
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_setup_accounts_hint
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_setup_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_setup_currency
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_setup_title
import com.naveenapps.expensemanager.feature.onboarding.resources.setup_currency
import com.naveenapps.expensemanager.feature.onboarding.resources.tap_to_change
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Title and one line under it, at the top of every onboarding page. */
@Composable
internal fun PageHeading(title: StringResource, body: StringResource) {
    EmText(text = stringResource(title), role = EmTextRole.Display)
    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
    EmText(text = stringResource(body), color = EmTextColor.Supporting)
}

@Composable
internal fun GoalsPage(
    goals: Set<OnboardingGoal>,
    onAction: (OnboardingFlowAction) -> Unit,
) {
    PageHeading(Res.string.flow_goals_title, Res.string.flow_goals_body)
    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))
    Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        OnboardingGoal.entries.forEach { goal ->
            val (icon, title) = goal.look()
            val selected = goal in goals
            EmCard(
                modifier = Modifier.fillMaxWidth(),
                selected = selected,
                onClick = { onAction(OnboardingFlowAction.ToggleGoal(goal)) },
            ) {
                EmListItem(
                    title = stringResource(title),
                    leading = { EmIconTile(icon = icon) },
                    trailing = {
                        EmCheckbox(
                            checked = selected,
                            onCheckedChange = { onAction(OnboardingFlowAction.ToggleGoal(goal)) },
                        )
                    },
                )
            }
        }
    }
}

private fun OnboardingGoal.look(): Pair<ImageVector, StringResource> = when (this) {
    OnboardingGoal.TRACK -> Icons.AutoMirrored.Outlined.ReceiptLong to Res.string.flow_goal_track
    OnboardingGoal.BUDGET -> Icons.Outlined.PieChart to Res.string.flow_goal_budget
    OnboardingGoal.BILLS -> Icons.Outlined.EventRepeat to Res.string.flow_goal_bills
    OnboardingGoal.DEBTS -> Icons.Outlined.People to Res.string.flow_goal_debts
    OnboardingGoal.BACKUP -> Icons.Outlined.CloudDone to Res.string.flow_goal_backup
}

@Composable
internal fun SetupPage(
    state: OnboardingFlowState,
    onAction: (OnboardingFlowAction) -> Unit,
) {
    PageHeading(Res.string.flow_setup_title, Res.string.flow_setup_body)
    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

    SetupLabel(Res.string.flow_setup_currency)
    EmCard(modifier = Modifier.fillMaxWidth()) {
        EmSettingItem(
            icon = Icons.Outlined.Payments,
            title = state.currency.name.ifBlank { stringResource(Res.string.setup_currency) },
            supporting = stringResource(Res.string.tap_to_change),
            trailing = EmSettingTrailing.valueOrChevron(state.currency.toDisplayValue()),
            onClick = { onAction(OnboardingFlowAction.ShowCurrencySelection) },
        )
    }
    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))

    SetupLabel(Res.string.flow_setup_accounts)
    EmCard(modifier = Modifier.fillMaxWidth()) {
        EmSettingItem(
            icon = Icons.Outlined.AccountBalanceWallet,
            title = state.accounts.joinToString(", ") { it.name }
                .ifBlank { stringResource(Res.string.create_new) },
            supporting = stringResource(Res.string.flow_setup_accounts_hint),
            trailing = EmSettingTrailing.valueOrChevron(state.accounts.size.takeIf { it > 0 }?.toString()),
            onClick = { onAction(OnboardingFlowAction.OpenAccounts) },
        )
    }
}

@Composable
private fun SetupLabel(text: StringResource) {
    EmText(text = stringResource(text), role = EmTextRole.Overline, color = EmTextColor.Supporting)
    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
}

@Composable
internal fun NotificationsPage(
    state: OnboardingFlowState,
    onAction: (OnboardingFlowAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(EmTheme.icons.hero)
            .background(EmTheme.colors.scheme.primaryContainer, EmTheme.shapes.xl),
        contentAlignment = Alignment.Center,
    ) {
        EmIcon(
            icon = Icons.Outlined.Notifications,
            contentDescription = null,
            size = EmTheme.icons.tile,
            tint = EmTheme.colors.scheme.primary,
        )
    }
    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
    PageHeading(Res.string.flow_notify_title, Res.string.flow_notify_body)
    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
    NotificationStream(samples = state.samples)
    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
    ReminderTimeCard(
        time = displayTimeOf(state.reminderHour, state.reminderMinute),
        onChange = { onAction(OnboardingFlowAction.ShowTimePicker) },
    )
}

@Composable
private fun ReminderTimeCard(time: String, onChange: () -> Unit) {
    EmCard(modifier = Modifier.fillMaxWidth(), variant = EmCardVariant.Filled) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.sm)
                .padding(vertical = EmTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
            ) {
                EmText(
                    text = stringResource(Res.string.flow_notify_time),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .alignByBaseline(),
                )
                EmText(text = time, role = EmTextRole.ItemTitle, modifier = Modifier.alignByBaseline())
            }
            EmButton(
                text = stringResource(Res.string.flow_notify_change),
                onClick = onChange,
                variant = EmButtonVariant.Tertiary,
            )
        }
    }
}
