package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.ui.permission.rememberNotificationPermission
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Reminder screen, shared since OpenSpec change add-ios-notifications (task 3.2). The
 * notification permission comes from core:designsystem's [rememberNotificationPermission]: asked
 * when the screen opens and it's still missing (as before), explained when Android wants a
 * rationale, and otherwise "turned off" with a button to the app's notification settings.
 */
@Composable
fun ReminderScreen(
    viewModel: ReminderViewModel = koinViewModel(),
) {
    val permission = rememberNotificationPermission()

    LaunchedEffect(permission.isGranted, permission.shouldShowRationale) {
        when {
            permission.isGranted -> viewModel.processAction(ReminderAction.PermissionGranted)

            permission.shouldShowRationale -> viewModel.processAction(ReminderAction.ShowPermissionRationale)

            else -> {
                viewModel.processAction(ReminderAction.PermissionNeeded)
                viewModel.processAction(ReminderAction.RequestPermission)
            }
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    // Re-check delivery whenever the screen shows, e.g. back from notification or battery settings.
    LifecycleResumeEffect(Unit) {
        viewModel.processAction(ReminderAction.RefreshDelivery)
        onPauseOrDispose { }
    }

    ObserveAsEvents(viewModel.event) {
        when (it) {
            ReminderEvent.RequestPermission -> permission.request()
            ReminderEvent.OpenSettings -> permission.openSettings()
        }
    }

    if (state.showTimePickerDialog) {
        ReminderTimePickerView(
            reminderTimeState = state.reminderTimeState,
            onAction = viewModel::processAction,
        )
    }

    ReminderScreenContent(
        state = state,
        onAction = viewModel::processAction,
    )
}
