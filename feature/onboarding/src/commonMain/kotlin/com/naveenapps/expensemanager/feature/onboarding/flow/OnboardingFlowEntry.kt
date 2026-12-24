package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.theme.EmIntroTypography
import com.naveenapps.expensemanager.core.designsystem.ui.permission.rememberNotificationPermission
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.core.settings.display.isDisplay24Hour
import org.koin.compose.viewmodel.koinViewModel

/**
 * The guided first run: three introduction pages, goals, setup and the notification question,
 * then Home. Shared since OpenSpec change add-ios-notifications (task 3.1): the notification
 * question uses core:designsystem's [rememberNotificationPermission]; the widget step is offered
 * only where the platform can pin one ([rememberCanAddWidget]).
 */
@Composable
fun OnboardingFlowScreen(
    shareRepository: ShareRepository? = null,
    viewModel: OnboardingFlowViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()
    val canAddWidget = rememberCanAddWidget()

    // Once the permission's status is known (iOS reads it asynchronously).
    LaunchedEffect(permission.isReady) {
        if (!permission.isReady) return@LaunchedEffect
        viewModel.processAction(
            OnboardingFlowAction.Start(
                canAskForNotifications = !permission.isGranted && permission.canShowSystemDialog(asksSoFar = 0),
                notificationsAllowed = permission.isGranted,
                canAddWidget = canAddWidget,
            ),
        )
    }

    EmIntroTypography {
        OnboardingFlowContent(
            state = state,
            onAction = viewModel::processAction,
            onAllowNotifications = {
                viewModel.processAction(OnboardingFlowAction.AllowNotifications)
                permission.request { granted ->
                    viewModel.processAction(OnboardingFlowAction.PermissionResult(granted, isDisplay24Hour()))
                }
            },
            onOpenPrivacy = {
                viewModel.processAction(OnboardingFlowAction.PrivacyOpened)
                shareRepository?.openPrivacy()
            },
        )
    }
}

/** The launcher can pin a widget and the app's widget isn't on the home screen yet (Android only). */
@Composable
internal expect fun rememberCanAddWidget(): Boolean
