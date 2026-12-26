package com.naveenapps.expensemanager.feature.settings.autobackup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSByteCountFormatter
import platform.Foundation.NSByteCountFormatterCountStyleFile
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.dateWithTimeIntervalSince1970

@Composable
internal actual fun rememberBackupTimeFormatter(): (Long) -> String = remember {
    val format = NSDateFormatter().apply {
        dateStyle = NSDateFormatterMediumStyle
        timeStyle = NSDateFormatterShortStyle
    }
    val formatter: (Long) -> String = { millis -> format.stringFromDate(NSDate.dateWithTimeIntervalSince1970(millis / 1000.0)) }
    formatter
}

@Composable
internal actual fun rememberFileSizeFormatter(): (Long) -> String = remember {
    val formatter: (Long) -> String = { bytes -> NSByteCountFormatter.stringFromByteCount(bytes, NSByteCountFormatterCountStyleFile) }
    formatter
}
