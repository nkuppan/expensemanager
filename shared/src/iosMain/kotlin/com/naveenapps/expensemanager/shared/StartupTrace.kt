package com.naveenapps.expensemanager.shared

import platform.Foundation.NSLog
import platform.Foundation.NSProcessInfo

/**
 * Launch timing on iOS: each step logs "EM_STARTUP <ms since SharedApp.start> <step>" to the system
 * log (Xcode's console, or the Mac's Console app with the iPhone selected and "EM_STARTUP" as the
 * filter). Only the first launch of the process is traced.
 */
internal object StartupTrace {
    private var startedAt: Double? = null
    private val seen = mutableSetOf<String>()

    fun mark(step: String) {
        val now = NSProcessInfo.processInfo.systemUptime
        val start = startedAt ?: now.also { startedAt = it }
        if (!seen.add(step)) return
        // The message is the format itself, with no varargs: Kotlin strings passed to NSLog's C
        // varargs crash at run time. "%" is escaped so the text can't be read as a format.
        NSLog("EM_STARTUP ${((now - start) * 1000).toLong()} ms $step".replace("%", "%%"))
    }
}
