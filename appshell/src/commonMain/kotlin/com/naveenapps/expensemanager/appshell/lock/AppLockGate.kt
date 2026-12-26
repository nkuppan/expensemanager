package com.naveenapps.expensemanager.appshell.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.naveenapps.expensemanager.appshell.resources.Res
import com.naveenapps.expensemanager.appshell.resources.app_lock_app_name
import com.naveenapps.expensemanager.appshell.resources.app_lock_description
import com.naveenapps.expensemanager.appshell.resources.app_lock_unlock
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerTheme
import com.naveenapps.expensemanager.core.designsystem.utils.BackHandler
import org.jetbrains.compose.resources.stringResource

/**
 * The app lock for both platforms (OpenSpec change add-ios-app-lock, D1). The lock is drawn
 * *over* [content] rather than replacing it, so locking again after a trip to the background
 * keeps the navigation back stack and any half-filled form. While locked, the content is hidden
 * from accessibility services and the lock screen takes every touch; it asks to unlock as soon
 * as it appears ([onUnlock] runs the platform's prompt).
 */
@Composable
fun AppLockGate(
    isLocked: Boolean,
    isDarkTheme: Boolean,
    onUnlock: () -> Unit,
    onBack: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isLocked) Modifier.clearAndSetSemantics { } else Modifier),
        ) {
            content()
        }

        if (isLocked) {
            ExpenseManagerTheme(isDarkTheme = isDarkTheme) {
                // Back must not reach the screens underneath the lock.
                BackHandler { onBack?.invoke() }
                LaunchedEffect(Unit) { onUnlock() }
                AppLockScreen(onUnlockClick = onUnlock)
            }
        }
    }
}

@Composable
fun AppLockScreen(
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(EmTheme.colors.scheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(EmTheme.spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            EmIcon(
                icon = Icons.Outlined.Lock,
                contentDescription = null,
                size = EmTheme.icons.hero,
                tint = EmTheme.colors.scheme.primary,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

            EmText(
                text = stringResource(Res.string.app_lock_app_name),
                role = EmTextRole.Display,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

            EmText(
                text = stringResource(Res.string.app_lock_description),
                color = EmTextColor.Supporting,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.xxxl))

            EmButton(
                text = stringResource(Res.string.app_lock_unlock),
                onClick = onUnlockClick,
                leadingIcon = Icons.Outlined.Fingerprint,
            )
        }
    }
}
