package com.naveenapps.expensemanager.feature.theme

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.feature.theme.resources.Res
import com.naveenapps.expensemanager.feature.theme.resources.dark
import com.naveenapps.expensemanager.feature.theme.resources.light
import com.naveenapps.expensemanager.feature.theme.resources.set_by_battery_saver
import com.naveenapps.expensemanager.feature.theme.resources.system_default
import org.jetbrains.compose.resources.stringResource

/** The name of this theme in the current language ("Light", "Dark", ...). */
@Composable
fun Theme.displayTitle(): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(Res.string.system_default)
    ThemeMode.LIGHT -> stringResource(Res.string.light)
    ThemeMode.DARK -> stringResource(Res.string.dark)
    ThemeMode.BATTERY_SAVER -> stringResource(Res.string.set_by_battery_saver)
}
