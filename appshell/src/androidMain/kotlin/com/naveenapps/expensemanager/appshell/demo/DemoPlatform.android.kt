package com.naveenapps.expensemanager.appshell.demo

import androidx.appcompat.app.AppCompatDelegate
import java.util.Currency
import java.util.Locale

internal actual fun demoAppLanguage(): String {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val locale = if (!appLocales.isEmpty) appLocales[0] else null
    return (locale ?: Locale.getDefault()).language
}

internal actual fun currencyFractionDigits(currencyCode: String): Int? = Currency.getInstance(currencyCode).defaultFractionDigits

internal actual fun deviceCurrencyCode(): String? = Currency.getInstance(Locale.getDefault()).currencyCode
