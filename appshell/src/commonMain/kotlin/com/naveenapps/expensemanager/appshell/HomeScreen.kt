package com.naveenapps.expensemanager.appshell

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmFab
import com.naveenapps.expensemanager.core.designsystem.em.EmNavigationBar
import com.naveenapps.expensemanager.core.designsystem.em.EmNavigationBarItem
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.utils.BackHandler
import com.naveenapps.expensemanager.feature.transaction.resources.Res as TransactionRes
import com.naveenapps.expensemanager.feature.transaction.resources.add_transaction
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Home: one back-stack entry with the bottom bar; switching tabs changes local state, not the back
 * stack. The tabs' content and the reminder overlay come from [platform].
 */
@Composable
internal fun HomeScreen(
    platform: PlatformShell,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val homeScreenBottomBarItems by viewModel.homeScreenBottomBarItems.collectAsStateWithLifecycle()
    val landingTab by viewModel.landingTab.collectAsStateWithLifecycle()
    val exitApp = platform.rememberExitApp()

    platform.HomeOverlay(viewModel)

    BackHandler {
        // Back goes to the tab the app opens on (Home unless changed in Settings), then exits.
        val startTab = landingTab ?: HomeScreenBottomBarItems.Home
        if (homeScreenBottomBarItems != startTab) {
            viewModel.setUISystem(startTab)
        } else {
            exitApp()
        }
    }

    // Until the "Open the app on" setting has loaded (a few ms; DataStore is already warm from
    // the splash screen), draw nothing rather than flash Home before switching tabs.
    if (landingTab == null) return

    EmScaffold(
        bottomBar = {
            EmNavigationBar {
                HomeScreenBottomBarItems.entries.forEach { uiSystem ->
                    HomeTabItem(uiSystem, homeScreenBottomBarItems == uiSystem) {
                        viewModel.setUISystem(uiSystem)
                    }
                }
            }
        },
        floatingActionButton = {
            // One "add transaction" button above the bar, bottom-right where people expect it.
            // Analysis has nothing to add and its charts run to the bottom, so it's left out.
            if (homeScreenBottomBarItems != HomeScreenBottomBarItems.Analysis) {
                EmFab(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(TransactionRes.string.add_transaction),
                    onClick = viewModel::openAddTransaction,
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(
                bottom = paddingValues.calculateBottomPadding(),
            ),
        ) {
            platform.HomeTab(homeScreenBottomBarItems)
        }
    }
}

@Composable
private fun RowScope.HomeTabItem(
    item: HomeScreenBottomBarItems,
    selected: Boolean,
    onClick: () -> Unit,
) {
    EmNavigationBarItem(
        selected = selected,
        onClick = onClick,
        painter = painterResource(item.icon),
        label = stringResource(item.label),
    )
}
