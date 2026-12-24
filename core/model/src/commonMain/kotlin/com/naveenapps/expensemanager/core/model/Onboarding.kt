package com.naveenapps.expensemanager.core.model

/**
 * Version of the first-run experience, sent with its analytics events and stored when a user
 * goes through it. 1 was the single setup screen (up to 1.4.35); 2 is the guided flow.
 */
const val ONBOARDING_VERSION = 2

/** What the user wants from the app. [key] is stored and sent to analytics: never change one. */
enum class OnboardingGoal(val key: String) {
    TRACK("track"),
    BUDGET("budget"),
    BILLS("bills"),
    DEBTS("debts"),
    BACKUP("backup"),
    ;

    companion object {
        fun fromKey(key: String?): OnboardingGoal? = entries.find { it.key == key }
    }
}

/** The screens of the guided flow, in order. [key] is stored and sent to analytics. */
enum class OnboardingStep(val key: String) {
    WELCOME("welcome"),
    HELP("help"),
    BENEFITS("benefits"),
    GOALS("goals"),
    SETUP("setup"),
    NOTIFICATIONS("notifications"),
    ;

    companion object {
        fun fromKey(key: String?): OnboardingStep? = entries.find { it.key == key }
    }
}

/** A row of Home's setup checklist. [key] is stored and sent to analytics. */
enum class SetupTask(val key: String) {
    FIRST_TRANSACTION("first_transaction"),
    BUDGET("budget"),
    BILL("bill"),
    DEBT("debt"),
    BACKUP("backup"),
    REMINDER("reminder"),
    WIDGET("widget"),
    ;

    companion object {
        fun fromKey(key: String?): SetupTask? = entries.find { it.key == key }
    }
}

/**
 * Home's setup checklist for someone who finished the guided flow. [tasks] is fixed when
 * onboarding ends, so rows don't appear and disappear later.
 */
data class SetupChecklist(
    val tasks: List<SetupTask>,
    val startedAt: Long,
    val isDismissed: Boolean = false,
    /** Rows already seen done: they stay done (and are logged once). */
    val doneTasks: Set<SetupTask> = emptySet(),
    val isCompleted: Boolean = false,
)
