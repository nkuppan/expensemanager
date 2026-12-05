package com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding

import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.core.model.OnboardingGoal
import com.naveenapps.expensemanager.core.model.OnboardingStep
import com.naveenapps.expensemanager.core.model.SetupChecklist
import com.naveenapps.expensemanager.core.model.SetupTask

/** The decisions of the guided onboarding, kept free of UI so iOS can share them. */
object OnboardingRules {

    const val MAX_CHECKLIST_TASKS = 4

    private const val CHECKLIST_DAYS = 14
    private const val DAY_MILLIS = 24L * 60 * 60 * 1000

    /** The notification screen is only worth showing when there is a system prompt to accept. */
    fun steps(canAskForNotifications: Boolean): List<OnboardingStep> = OnboardingStep.entries
        .filter { it != OnboardingStep.NOTIFICATIONS || canAskForNotifications }

    /** Skip is offered on the introduction and on Goals. */
    fun skipTarget(step: OnboardingStep): OnboardingStep? = when (step) {
        OnboardingStep.WELCOME, OnboardingStep.HELP, OnboardingStep.BENEFITS -> OnboardingStep.GOALS
        OnboardingStep.GOALS -> OnboardingStep.SETUP
        OnboardingStep.SETUP, OnboardingStep.NOTIFICATIONS -> null
    }

    /**
     * The first expense always leads. Then the rows for the chosen goals, then the reminder
     * (only while notifications aren't allowed) and the widget, at most [MAX_CHECKLIST_TASKS].
     * With no goals: first expense, budget, reminder.
     */
    fun checklist(
        goals: Set<OnboardingGoal>,
        notificationsAllowed: Boolean,
        canAddWidget: Boolean,
    ): List<SetupTask> = buildList {
        add(SetupTask.FIRST_TRANSACTION)
        if (goals.isEmpty() || OnboardingGoal.BUDGET in goals) add(SetupTask.BUDGET)
        if (OnboardingGoal.BILLS in goals) add(SetupTask.BILL)
        if (OnboardingGoal.DEBTS in goals) add(SetupTask.DEBT)
        if (OnboardingGoal.BACKUP in goals) add(SetupTask.BACKUP)
        if (!notificationsAllowed) add(SetupTask.REMINDER)
        if (canAddWidget && OnboardingGoal.TRACK in goals) add(SetupTask.WIDGET)
    }.take(MAX_CHECKLIST_TASKS)

    /** Summary stays first, the goals' sections follow, the rest keep their default order. */
    fun homeOrder(goals: Set<OnboardingGoal>): List<DashboardSection> {
        val wanted = OnboardingGoal.entries.filter { it in goals }.mapNotNull {
            when (it) {
                OnboardingGoal.TRACK -> DashboardSection.TRANSACTIONS
                OnboardingGoal.BUDGET -> DashboardSection.BUDGETS
                OnboardingGoal.BILLS -> DashboardSection.UPCOMING
                OnboardingGoal.DEBTS -> DashboardSection.DEBTS
                OnboardingGoal.BACKUP -> null
            }
        }
        if (wanted.isEmpty()) return DashboardSection.DEFAULT_ORDER
        val top = listOf(DashboardSection.SUMMARY) + wanted
        return top + (DashboardSection.DEFAULT_ORDER - top.toSet())
    }

    /** Hidden once closed, completed, or two weeks old. */
    fun isChecklistVisible(checklist: SetupChecklist, now: Long): Boolean = !checklist.isDismissed &&
        !checklist.isCompleted &&
        now - checklist.startedAt < CHECKLIST_DAYS * DAY_MILLIS

    fun daysSince(startedAt: Long, now: Long): Int = ((now - startedAt) / DAY_MILLIS).toInt().coerceAtLeast(0)
}
