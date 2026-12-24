package com.naveenapps.expensemanager.feature.debt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

@Composable
internal actual fun rememberShareText(): (title: String, text: String) -> Unit = remember {
    { _, text ->
        val controller = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(controller, true, null)
    }
}
