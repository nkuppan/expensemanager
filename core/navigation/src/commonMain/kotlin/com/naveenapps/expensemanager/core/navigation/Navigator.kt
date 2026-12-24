package com.naveenapps.expensemanager.core.navigation

import kotlinx.coroutines.flow.MutableSharedFlow

abstract class Navigator {
    val navigationCommands =
        MutableSharedFlow<NavigationCommand>(extraBufferCapacity = Int.MAX_VALUE)

    fun navigateUp() {
        navigationCommands.tryEmit(NavigationCommand.NavigateUp)
    }
}

abstract class AppComposeNavigator : Navigator() {

    abstract fun navigate(route: Any)

    abstract fun <T> navigateUpWithResult(key: String, result: T, route: String?)

    abstract fun <T> navigateBackWithResult(key: String, result: T)

    abstract fun navigateBackWithMultipleResult(values: MutableMap<String, Any>)

    abstract fun popUpTo(route: String, inclusive: Boolean)

    abstract fun navigateAndClearBackStack(route: Any)

    /** Replaces the back stack with [routes], e.g. Home then TransactionCreate on top. */
    abstract fun resetBackStackTo(routes: List<Any>)

    abstract fun popBackStack()

    /** Closes the current screen and opens [route] in its place. */
    abstract fun replaceCurrent(route: Any)
}
