package com.naveenapps.expensemanager.feature.settings.autobackup

import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.text.DateFormat

@Composable
internal actual fun rememberBackupTimeFormatter(): (Long) -> String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale) }
    return { millis -> format.format(millis) }
}

@Composable
internal actual fun rememberFileSizeFormatter(): (Long) -> String {
    val context = LocalContext.current
    return remember(context) { { bytes -> Formatter.formatShortFileSize(context, bytes) } }
}
