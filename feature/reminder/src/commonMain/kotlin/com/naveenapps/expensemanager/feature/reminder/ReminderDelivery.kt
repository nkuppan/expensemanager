package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.feature.reminder.resources.Res
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_battery_allow
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_battery_body
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_battery_brand
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_battery_title
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_blocked_body
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_blocked_title
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_last_run
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_more_help
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_not_run_yet
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_turn_on
import org.jetbrains.compose.resources.stringResource

/**
 * "Is my reminder actually arriving?": when it last ran, plus a fix for each known reason it
 * might not show (notifications off, battery optimisation, phone makers' battery savers).
 */
@Composable
internal fun ReminderDeliverySection(
    state: ReminderState,
    onAction: (ReminderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val platform = rememberReminderPlatform()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md)) {
        EmCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(EmTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
            ) {
                EmIcon(
                    icon = Icons.Rounded.History,
                    contentDescription = null,
                    tint = EmTheme.colors.scheme.onSurfaceVariant,
                )
                EmText(
                    text = state.lastReminderRunAt?.let { at ->
                        stringResource(Res.string.reminder_last_run, platform.relativeTime(at))
                    } ?: stringResource(Res.string.reminder_not_run_yet),
                    color = EmTextColor.Supporting,
                )
            }
        }

        if (state.deliveryBlock != null) {
            DeliveryWarning(
                icon = Icons.Rounded.NotificationsOff,
                title = stringResource(Res.string.reminder_blocked_title),
                body = stringResource(Res.string.reminder_blocked_body),
                action = stringResource(Res.string.reminder_turn_on),
                onAction = {
                    onAction(ReminderAction.DeliveryFixOpened(REASON_NOTIFICATIONS))
                    platform.openNotificationSettings()
                },
            )
        }

        if (state.isBatteryOptimised) {
            val brand = platform.phoneBrand
            DeliveryWarning(
                icon = Icons.Rounded.BatteryAlert,
                title = stringResource(Res.string.reminder_battery_title),
                body = stringResource(Res.string.reminder_battery_body) +
                    (brand?.let { "\n\n" + stringResource(Res.string.reminder_battery_brand, it.displayName) } ?: ""),
                action = stringResource(Res.string.reminder_battery_allow),
                onAction = {
                    onAction(ReminderAction.DeliveryFixOpened(REASON_BATTERY))
                    platform.openBatterySettings()
                },
                secondaryAction = brand?.let { stringResource(Res.string.reminder_more_help) },
                onSecondaryAction = {
                    brand?.let { platform.openUrl("https://dontkillmyapp.com/${it.slug}") }
                },
            )
        }
    }
}

@Composable
private fun DeliveryWarning(
    icon: ImageVector,
    title: String,
    body: String,
    action: String,
    onAction: () -> Unit,
    secondaryAction: String? = null,
    onSecondaryAction: () -> Unit = {},
) {
    EmCard(modifier = Modifier.fillMaxWidth(), variant = EmCardVariant.Error) {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                EmIcon(icon = icon, contentDescription = null, size = EmTheme.icons.md)
                EmText(text = title, role = EmTextRole.SectionTitle)
            }
            EmText(text = body, role = EmTextRole.Supporting)
            Row(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
                EmButton(text = action, onClick = onAction, variant = EmButtonVariant.Secondary)
                if (secondaryAction != null) {
                    EmButton(
                        text = secondaryAction,
                        onClick = onSecondaryAction,
                        variant = EmButtonVariant.Tertiary,
                    )
                }
            }
        }
    }
}

private const val REASON_NOTIFICATIONS = "notifications_off"
private const val REASON_BATTERY = "battery"
