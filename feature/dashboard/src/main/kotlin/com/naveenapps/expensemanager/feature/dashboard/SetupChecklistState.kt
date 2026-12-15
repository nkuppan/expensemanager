package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.SetupTask

/** Which "Get started" card Home shows. */
enum class SetupChecklistMode {
    /** Not known yet: draw nothing, so neither card flashes up. */
    LOADING,

    /** Onboarded before the guided flow: the earlier two-step card. */
    LEGACY,

    /** The checklist made at the end of the guided onboarding. */
    CHECKLIST,

    /** That checklist is finished, closed or too old. */
    HIDDEN,
}

@Stable
data class SetupChecklistState(
    val mode: SetupChecklistMode = SetupChecklistMode.LOADING,
    val remaining: List<SetupTask> = emptyList(),
    val done: List<SetupTask> = emptyList(),
)
