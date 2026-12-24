package com.naveenapps.expensemanager.appshell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.appshell.resources.Res
import com.naveenapps.expensemanager.appshell.resources.reminder_primer_description
import com.naveenapps.expensemanager.appshell.resources.reminder_primer_footnote
import com.naveenapps.expensemanager.appshell.resources.reminder_primer_not_now
import com.naveenapps.expensemanager.appshell.resources.reminder_primer_title
import com.naveenapps.expensemanager.appshell.resources.reminder_primer_turn_on
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmModalSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.permission.rememberNotificationPermission
import org.jetbrains.compose.resources.stringResource

/**
 * The reminder primer on Home, shared since OpenSpec change add-ios-notifications (task 3.1; it was
 * :app's AndroidShell.HomeOverlay): never forces the reminder on and never shows the system dialog
 * cold. When notifications are allowed it only reschedules (respecting a reminder switched off);
 * otherwise the explainer asks once, right after the first saved transaction.
 */
@Composable
fun ReminderPrimerOverlay(viewModel: HomeViewModel) {
    val permission = rememberNotificationPermission()
    val canNotify = permission.isGranted
    val shouldOfferReminderPrimer by viewModel.shouldOfferReminderPrimer.collectAsStateWithLifecycle()
    val firstSavePending by viewModel.firstSavePending.collectAsStateWithLifecycle()

    LaunchedEffect(canNotify) {
        if (canNotify) viewModel.restartReminderIfEnabled()
    }

    // After the first expense there's nothing to ask when notifications are already allowed.
    LaunchedEffect(firstSavePending, canNotify) {
        if (firstSavePending && canNotify) viewModel.onFirstSaveNothingToAsk()
    }

    if (shouldOfferReminderPrimer && !canNotify) {
        LaunchedEffect(Unit) { viewModel.onReminderPrimerShown() }
        ReminderPrimerSheet(
            onTurnOn = {
                viewModel.onReminderPrimerAccepted()
                permission.request { granted ->
                    viewModel.onNotificationPermissionResult(granted)
                    // The user just said yes in the system dialog, so switching the reminder on
                    // is what they asked for.
                    if (granted) viewModel.turnOnNotification()
                }
            },
            onNotNow = viewModel::onReminderPrimerDismissed,
        )
    }
}

/**
 * In-app explainer shown once, after the first saved transaction, before the system
 * notification-permission dialog. Asking with context (and after the user has seen value)
 * gets far more "Allow" taps than a cold system prompt on first launch.
 */
@Composable
fun ReminderPrimerSheet(
    onTurnOn: () -> Unit,
    onNotNow: () -> Unit,
) {
    EmModalSheet(onDismissRequest = onNotNow) {
        ReminderPrimerContent(onTurnOn = onTurnOn, onNotNow = onNotNow)
    }
}

@Composable
internal fun ReminderPrimerContent(
    onTurnOn: () -> Unit,
    onNotNow: () -> Unit,
) {
    // Scrollable so "Turn on" stays reachable in landscape or with a very large font size.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = EmTheme.spacing.xl)
            .padding(bottom = EmTheme.spacing.lg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(
            modifier = Modifier
                .size(EmTheme.icons.hero)
                .clip(EmTheme.shapes.pill)
                .background(EmTheme.colors.scheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            EmIcon(
                icon = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = EmTheme.colors.scheme.primary,
            )
        }

        Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

        EmText(
            text = stringResource(Res.string.reminder_primer_title),
            role = EmTextRole.ScreenTitle,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

        EmText(
            text = stringResource(Res.string.reminder_primer_description),
            color = EmTextColor.Supporting,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(EmTheme.spacing.xxl))

        EmButton(
            text = stringResource(Res.string.reminder_primer_turn_on),
            onClick = onTurnOn,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        )

        Spacer(modifier = Modifier.height(EmTheme.spacing.xs))

        EmButton(
            text = stringResource(Res.string.reminder_primer_not_now),
            onClick = onNotNow,
            modifier = Modifier.fillMaxWidth(),
            variant = EmButtonVariant.Tertiary,
        )

        EmText(
            text = stringResource(Res.string.reminder_primer_footnote),
            role = EmTextRole.Supporting,
            color = EmTextColor.Supporting,
            textAlign = TextAlign.Center,
        )
    }
}
