package com.naveenapps.expensemanager.appshell

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.appshell.resources.Res
import com.naveenapps.expensemanager.appshell.resources.not_available_yet_body
import com.naveenapps.expensemanager.appshell.resources.not_available_yet_title
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyState
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * Stands in for a screen that is still platform code on a platform that doesn't have it yet (iOS,
 * OpenSpec change add-shared-app-shell, D7). [showBack] is false inside Home's tabs.
 */
@Composable
fun NotAvailableYetScreen(showBack: Boolean = true) {
    val navigator = koinInject<AppComposeNavigator>()
    EmScaffold(
        topBar = {
            if (showBack) {
                EmTopBar(
                    title = null,
                    navigation = EmTopBarNavigation.Back,
                    onNavigationClick = navigator::popBackStack,
                )
            }
        },
    ) { padding ->
        EmEmptyState(
            icon = Icons.Outlined.Construction,
            title = stringResource(Res.string.not_available_yet_title),
            body = stringResource(Res.string.not_available_yet_body),
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }
}
