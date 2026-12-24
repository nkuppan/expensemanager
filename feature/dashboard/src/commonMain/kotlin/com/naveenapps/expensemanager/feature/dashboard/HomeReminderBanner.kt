package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.core.designsystem.ui.permission.rememberNotificationPermission
import com.naveenapps.expensemanager.core.settings.display.displayTimeOf
import com.naveenapps.expensemanager.core.settings.display.isDisplay24Hour
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_body
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_body_with_time
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_not_now
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_title
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_title_with_time
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_turn_on
import com.naveenapps.expensemanager.feature.dashboard.resources.reminder_banner_turn_on_at
import org.jetbrains.compose.resources.stringResource

/**
 * "Daily reminders are off" on Home: a second, gentle chance for users who skipped or denied the
 * reminder ask after their first expense. Shown while notifications are blocked (and the state
 * allows it, see [DashboardState.showReminderBanner]).
 *
 * "Turn on" shows the system dialog while the platform still allows it, and opens the app's
 * notification settings once it doesn't (Android: after a denial with no rationale to show; iOS:
 * after the first answer). Allowing notifications either way switches the daily reminder on.
 * Shared since OpenSpec change add-ios-notifications (task 3.1).
 */
@Composable
internal fun ReminderBannerItem(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val permission = rememberNotificationPermission()
    val canNotify = permission.isGranted

    // Allowed since the last look (back from Settings, say): restart a reminder that's on.
    var wasAllowed by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(canNotify) {
        if (canNotify && wasAllowed == false) onAction(DashboardAction.NotificationsAllowed)
        wasAllowed = canNotify
    }

    if (!state.showReminderBanner(canNotify)) return

    LaunchedEffect(Unit) { onAction(DashboardAction.ReminderBannerShown) }
    val suggestedTime = state.suggestedReminderTime?.let { displayTimeOf(it.hour, it.minute) }
    HomeReminderBanner(
        modifier = modifier,
        suggestedTime = suggestedTime,
        onTurnOn = {
            val is24Hour = isDisplay24Hour()
            if (permission.canShowSystemDialog(state.notificationPermissionAsks)) {
                onAction(DashboardAction.ReminderBannerTurnOn(DashboardViewModel.REMINDER_METHOD_DIALOG, is24Hour))
                permission.request { granted -> onAction(DashboardAction.ReminderPermissionResult(granted)) }
            } else {
                onAction(DashboardAction.ReminderBannerTurnOn(DashboardViewModel.REMINDER_METHOD_SETTINGS, is24Hour))
                permission.openSettings()
            }
        },
        onNotNow = { onAction(DashboardAction.DismissReminderBanner) },
    )
}

@Composable
internal fun HomeReminderBanner(
    onTurnOn: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
    suggestedTime: String? = null,
) {
    EmCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(
                start = EmTheme.spacing.lg,
                end = EmTheme.spacing.sm,
                top = EmTheme.spacing.lg,
                bottom = EmTheme.spacing.sm,
            ),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(EmTheme.shapes.md)
                        .background(EmTheme.colors.scheme.primary.tint()),
                    contentAlignment = Alignment.Center,
                ) {
                    EmIcon(
                        icon = Icons.Outlined.NotificationsOff,
                        contentDescription = null,
                        tint = EmTheme.colors.scheme.primary,
                    )
                }
                Spacer(modifier = Modifier.width(EmTheme.spacing.md))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = EmTheme.spacing.sm),
                ) {
                    EmText(
                        text = if (suggestedTime != null) {
                            stringResource(Res.string.reminder_banner_title_with_time, suggestedTime)
                        } else {
                            stringResource(Res.string.reminder_banner_title)
                        },
                        role = EmTextRole.SectionTitle,
                    )
                    EmText(
                        text = if (suggestedTime != null) {
                            stringResource(Res.string.reminder_banner_body_with_time)
                        } else {
                            stringResource(Res.string.reminder_banner_body)
                        },
                        role = EmTextRole.Supporting,
                        color = EmTextColor.Supporting,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = EmTheme.spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmButton(
                    text = stringResource(Res.string.reminder_banner_not_now),
                    onClick = onNotNow,
                    variant = EmButtonVariant.Tertiary,
                )
                EmButton(
                    text = if (suggestedTime != null) {
                        stringResource(Res.string.reminder_banner_turn_on_at, suggestedTime)
                    } else {
                        stringResource(Res.string.reminder_banner_turn_on)
                    },
                    onClick = onTurnOn,
                    variant = EmButtonVariant.Secondary,
                )
            }
        }
    }
}
