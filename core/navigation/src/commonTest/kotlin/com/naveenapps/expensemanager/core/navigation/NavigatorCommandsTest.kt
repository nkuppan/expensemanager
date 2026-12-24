package com.naveenapps.expensemanager.core.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

/**
 * Every navigator call emits the command the Android handler applies (OpenSpec change
 * make-navigation-interface-multiplatform). Runs on the JVM and the iOS simulator. The commands
 * flow has no replay, so the test subscribes before calling.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NavigatorCommandsTest {

    private fun assertCommands(expected: List<NavigationCommand>, calls: (AppComposeNavigator) -> Unit) = runTest {
        val navigator = ExpenseManagerComposeNavigator()
        val emitted = mutableListOf<NavigationCommand>()
        val collecting = launch(UnconfinedTestDispatcher(testScheduler)) { navigator.navigationCommands.toList(emitted) }
        calls(navigator)
        collecting.cancel()
        assertEquals(expected, emitted)
    }

    @Test
    fun navigateGoesToTheRoute() = assertCommands(listOf(NavigationCommand.NavigateTo(ExpenseManagerScreens.Settings))) {
        it.navigate(ExpenseManagerScreens.Settings)
    }

    @Test
    fun navigateAndClearBackStackSetsTheFlag() = assertCommands(listOf(NavigationCommand.NavigateToRoute(ExpenseManagerScreens.Home, clearBackStack = true))) {
        it.navigateAndClearBackStack(ExpenseManagerScreens.Home)
    }

    @Test
    fun replaceCurrentIsOneCommand() = assertCommands(listOf(NavigationCommand.ReplaceCurrent(ExpenseManagerScreens.Settings))) {
        it.replaceCurrent(ExpenseManagerScreens.Settings)
    }

    @Test
    fun resetBackStackKeepsTheOrder() {
        val routes = listOf(ExpenseManagerScreens.Home, ExpenseManagerScreens.TransactionCreate(id = null))
        assertCommands(listOf(NavigationCommand.ResetBackStack(routes))) { it.resetBackStackTo(routes) }
    }

    @Test
    fun resetToNothingEmitsNothing() = assertCommands(emptyList()) {
        it.resetBackStackTo(emptyList())
    }

    @Test
    fun backCommands() = assertCommands(
        listOf(
            NavigationCommand.PopBackStack,
            NavigationCommand.NavigateUp,
            NavigationCommand.PopUpToRoute("settings", inclusive = true),
        ),
    ) {
        it.popBackStack()
        it.navigateUp()
        it.popUpTo("settings", inclusive = true)
    }

    @Test
    fun resultCommands() = assertCommands(
        listOf(
            NavigationCommand.NavigateUpWithResult("picked", 3, "home"),
            NavigationCommand.NavigateBackWithResult("picked", "food"),
            NavigationCommand.NavigateBackWithMultipleResult(mapOf("a" to 1, "b" to "two")),
        ),
    ) {
        it.navigateUpWithResult("picked", 3, "home")
        it.navigateBackWithResult("picked", "food")
        it.navigateBackWithMultipleResult(mutableMapOf("a" to 1, "b" to "two"))
    }
}
