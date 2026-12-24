package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingTrailing
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.feature.reminder.resources.Res
import com.naveenapps.expensemanager.feature.reminder.resources.notification_permission_message
import com.naveenapps.expensemanager.feature.reminder.resources.notification_time
import com.naveenapps.expensemanager.feature.reminder.resources.open_settings
import com.naveenapps.expensemanager.feature.reminder.resources.permission_disabled
import com.naveenapps.expensemanager.feature.reminder.resources.permission_required_title
import com.naveenapps.expensemanager.feature.reminder.resources.reminder
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_notification
import com.naveenapps.expensemanager.feature.reminder.resources.reminder_notification_message
import com.naveenapps.expensemanager.feature.reminder.resources.request_permission
import com.naveenapps.expensemanager.feature.reminder.resources.schedule
import com.naveenapps.expensemanager.feature.reminder.resources.upcoming_alerts_description
import com.naveenapps.expensemanager.feature.reminder.resources.upcoming_alerts_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReminderScreenContent(
    state: ReminderState,
    onAction: (ReminderAction) -> Unit,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(ReminderAction.ClosePage)
                },
                title = stringResource(Res.string.reminder),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = EmTheme.spacing.xl),
        ) {
            if (state.showPermissionMessage.not()) {
                Spacer(modifier = Modifier.height(EmTheme.spacing.md))

                // Reminder toggle card
                EmCard {
                    SwitchSettingsItem(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(Res.string.reminder_notification),
                        description = stringResource(Res.string.reminder_notification_message),
                        checked = state.reminderStatus,
                        onCheckedChange = { status ->
                            onAction.invoke(ReminderAction.ChangeReminderStatus(status))
                        },
                    )
                }

                Spacer(modifier = Modifier.height(EmTheme.spacing.lg))

                // Time picker card
                AnimatedVisibility(
                    visible = state.reminderStatus,
                    enter = fadeIn(tween(200)) + expandVertically(tween(250)),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
                ) {
                    Column {
                        EmText(
                            text = stringResource(Res.string.schedule),
                            modifier = Modifier.padding(bottom = EmTheme.spacing.sm, start = EmTheme.spacing.xs),
                            role = EmTextRole.Overline,
                            color = EmTextColor.Supporting,
                        )

                        EmCard(modifier = Modifier.padding(bottom = EmTheme.spacing.lg)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAction.invoke(ReminderAction.ShowReminderDialog)
                                    }
                                    .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.lg),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
                            ) {
                                EmIconTile(icon = Icons.Rounded.AccessTime)
                                Column(modifier = Modifier.weight(1f)) {
                                    EmText(
                                        text = stringResource(Res.string.notification_time),
                                        role = EmTextRole.Supporting,
                                        color = EmTextColor.Supporting,
                                    )
                                    Spacer(modifier = Modifier.height(EmTheme.spacing.xxs))
                                    EmText(
                                        text = state.reminderTime,
                                        role = EmTextRole.SectionTitle,
                                    )
                                }
                                EmIcon(
                                    icon = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    size = EmTheme.icons.md,
                                    tint = EmTheme.colors.scheme.onSurfaceVariant,
                                )
                            }
                        }

                        ReminderDeliverySection(
                            state = state,
                            onAction = onAction,
                            modifier = Modifier.padding(bottom = EmTheme.spacing.lg),
                        )
                    }
                }

                // Heads-up before recurring payments: its own switch, independent of the reminder.
                EmCard {
                    SwitchSettingsItem(
                        icon = Icons.Rounded.EventRepeat,
                        title = stringResource(Res.string.upcoming_alerts_title),
                        description = stringResource(Res.string.upcoming_alerts_description),
                        checked = state.upcomingAlertsOn,
                        onCheckedChange = { on ->
                            onAction.invoke(ReminderAction.ChangeUpcomingAlerts(on))
                        },
                    )
                }
            } else {
                // Permission required state
                Spacer(modifier = Modifier.height(EmTheme.spacing.xxxl))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(EmTheme.icons.hero)
                            .clip(EmTheme.shapes.pill)
                            .background(EmTheme.colors.scheme.errorContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        EmIcon(
                            icon = Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = EmTheme.colors.scheme.onErrorContainer,
                        )
                    }

                    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

                    EmText(
                        text = stringResource(Res.string.permission_required_title),
                        role = EmTextRole.SectionTitle,
                    )

                    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

                    val textToShow = if (state.shouldShowRationale) {
                        stringResource(Res.string.notification_permission_message)
                    } else {
                        stringResource(Res.string.permission_disabled)
                    }

                    EmText(
                        text = textToShow,
                        color = EmTextColor.Supporting,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = EmTheme.spacing.xl),
                    )

                    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

                    val isRationale = state.shouldShowRationale
                    EmButton(
                        text = stringResource(
                            if (isRationale) {
                                Res.string.request_permission
                            } else {
                                Res.string.open_settings
                            },
                        ),
                        onClick = {
                            if (isRationale) {
                                onAction.invoke(ReminderAction.RequestPermission)
                            } else {
                                onAction.invoke(ReminderAction.OpenSettings)
                            }
                        },
                        leadingIcon = if (isRationale) {
                            Icons.Rounded.Notifications
                        } else {
                            Icons.Rounded.Settings
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchSettingsItem(
    title: String,
    description: String,
    checked: Boolean,
    icon: ImageVector,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    EmSettingItem(
        icon = icon,
        title = title,
        supporting = description,
        trailing = EmSettingTrailing.Toggle(checked, onCheckedChange),
        modifier = modifier,
    )
}
