package com.naveenapps.expensemanager.appshell.demo

import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.currencyCode
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

// The app's language: iOS's per-app language (Settings → the app → Language) is what the bundle
// runs in.
internal actual fun demoAppLanguage(): String = (NSBundle.mainBundle.preferredLocalizations.firstOrNull() as? String)?.substringBefore('-')?.substringBefore('_')
    ?: NSLocale.currentLocale.languageCode

internal actual fun currencyFractionDigits(currencyCode: String): Int? {
    val formatter = NSNumberFormatter()
    formatter.numberStyle = NSNumberFormatterCurrencyStyle
    formatter.currencyCode = currencyCode
    return formatter.maximumFractionDigits.toInt()
}

internal actual fun deviceCurrencyCode(): String? = NSLocale.currentLocale.currencyCode
