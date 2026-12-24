package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.model.AppLocale

// Shared by Android's LocaleRepositoryImpl and iOS's IosLocaleRepository (OpenSpec change
// add-ios-theme-and-language).

const val SYSTEM_DEFAULT_LOCALE_TAG = ""

val defaultLocale = AppLocale(SYSTEM_DEFAULT_LOCALE_TAG)

// Ordered by actual on-device/app language usage rather than raw speaker counts. These
// diverge in populous markets where a large share of smartphone users default to English
// for apps despite it not being the majority spoken language (India, Nigeria, Philippines,
// Pakistan), versus markets like Indonesia, Brazil, and Japan where the local language is
// used on-device almost universally. System default and English stay first since one is a
// meta-option and the other is the app's base/fallback language.
val APP_LOCALES: List<AppLocale> = listOf(
    defaultLocale,
    AppLocale("en"),
    AppLocale("zh"),
    AppLocale("es"),
    AppLocale("id"),
    AppLocale("pt"),
    AppLocale("hi"),
    AppLocale("ar"),
    AppLocale("ru"),
    AppLocale("fr"),
    AppLocale("ja"),
    AppLocale("vi"),
    AppLocale("tr"),
    AppLocale("de"),
    AppLocale("ko"),
    AppLocale("it"),
    AppLocale("pl"),
)
