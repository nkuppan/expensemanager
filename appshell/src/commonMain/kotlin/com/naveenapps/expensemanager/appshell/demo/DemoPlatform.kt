package com.naveenapps.expensemanager.appshell.demo

/** The language the app shows ("de", "ja"…): its own choice if set, else the device's. */
internal expect fun demoAppLanguage(): String

/** Decimal places of [currencyCode] (2 for USD, 0 for JPY), or null if unknown. */
internal expect fun currencyFractionDigits(currencyCode: String): Int?

/** The currency of the device's region, or null. */
internal expect fun deviceCurrencyCode(): String?
