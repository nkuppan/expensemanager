package com.naveenapps.expensemanager.feature.dashboard

import com.naveenapps.expensemanager.core.model.SetupTask

sealed class SetupChecklistAction {

    /** What only the screen can see, sent on every return to Home. */
    data class PhoneState(val notificationsAllowed: Boolean, val hasWidget: Boolean) : SetupChecklistAction()

    /** A step's row or button was tapped. */
    data class Tap(val task: SetupTask) : SetupChecklistAction()

    /** The system notification prompt was requested from the reminder step. */
    data object PermissionAsked : SetupChecklistAction()

    data class PermissionResult(val granted: Boolean) : SetupChecklistAction()

    data object Dismiss : SetupChecklistAction()
}
