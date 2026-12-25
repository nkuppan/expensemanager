package com.naveenapps.expensemanager.core.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.navOptions

/**
 * Applies the navigator's commands to [navController] until the caller's scope ends. The one place
 * that touches NavController (MainScreen). Android-only: the commands and the navigator are shared
 * code (OpenSpec change make-navigation-interface-multiplatform, design D3).
 */
suspend fun AppComposeNavigator.handleNavigationCommands(navController: NavController) {
    navigationCommands.collect { navController.handleComposeNavigationCommand(it) }
}

private fun NavController.handleComposeNavigationCommand(navigationCommand: NavigationCommand) {
    // Guard against a navigation command firing twice for the same in-flight transition —
    // e.g. a fast double-tap on a toolbar back arrow, or the system back gesture racing
    // with our own popBackStack()/navigate() call. Once a transition starts, the current
    // entry's lifecycle moves away from RESUMED before it's actually removed from the back
    // stack, so a redundant command arriving mid-transition is safely ignored here instead
    // of crashing with IllegalStateException from NavControllerImpl.
    if (!isCurrentEntryResumed()) return

    when (navigationCommand) {
        is NavigationCommand.NavigateToRoute -> {
            navigate(navigationCommand.route, if (navigationCommand.clearBackStack) navOptions { popUpTo(0) } else null)
        }

        NavigationCommand.NavigateUp -> navigateUp()

        is NavigationCommand.PopUpToRoute -> popBackStack(
            navigationCommand.route,
            navigationCommand.inclusive,
        )

        is NavigationCommand.NavigateUpWithResult<*> -> {
            navUpWithResult(navigationCommand)
        }

        NavigationCommand.PopBackStack -> {
            popBackStack()
        }

        is NavigationCommand.NavigateBackWithResult<*> -> {
            previousBackStackEntry?.savedStateHandle?.set(
                navigationCommand.key,
                navigationCommand.result,
            )
            popBackStack()
        }

        is NavigationCommand.NavigateBackWithMultipleResult -> {
            navigationCommand.values.forEach {
                previousBackStackEntry?.savedStateHandle?.set(
                    it.key,
                    it.value,
                )
            }
            popBackStack()
        }

        is NavigationCommand.NavigateTo -> {
            navigate(navigationCommand.route)
        }

        is NavigationCommand.ReplaceCurrent -> {
            val current = currentDestination?.id
            navigate(navigationCommand.route) {
                if (current != null) popUpTo(current) { inclusive = true }
            }
        }

        is NavigationCommand.ResetBackStack -> {
            navigationCommand.routes.forEachIndexed { index, route ->
                if (index == 0) {
                    navigate(route) { popUpTo(0) }
                } else {
                    navigate(route)
                }
            }
        }
    }
}

private fun NavController.isCurrentEntryResumed(): Boolean = currentBackStackEntry?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) ?: true

private fun NavController.navUpWithResult(
    navigationCommand: NavigationCommand.NavigateUpWithResult<*>,
) {
    val backStackEntry =
        navigationCommand.route?.let { getBackStackEntry(it) }
            ?: previousBackStackEntry
    backStackEntry?.savedStateHandle?.set(
        navigationCommand.key,
        navigationCommand.result,
    )

    navigationCommand.route?.let {
        popBackStack(it, false)
    } ?: run {
        navigateUp()
    }
}
