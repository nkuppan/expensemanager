package com.naveenapps.expensemanager.feature.language

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.model.AppLocale
import com.naveenapps.expensemanager.feature.language.resources.Res
import com.naveenapps.expensemanager.feature.language.resources.language
import com.naveenapps.expensemanager.feature.language.resources.language_arabic
import com.naveenapps.expensemanager.feature.language.resources.language_chinese
import com.naveenapps.expensemanager.feature.language.resources.language_english
import com.naveenapps.expensemanager.feature.language.resources.language_french
import com.naveenapps.expensemanager.feature.language.resources.language_german
import com.naveenapps.expensemanager.feature.language.resources.language_hindi
import com.naveenapps.expensemanager.feature.language.resources.language_indonesian
import com.naveenapps.expensemanager.feature.language.resources.language_italian
import com.naveenapps.expensemanager.feature.language.resources.language_japanese
import com.naveenapps.expensemanager.feature.language.resources.language_korean
import com.naveenapps.expensemanager.feature.language.resources.language_polish
import com.naveenapps.expensemanager.feature.language.resources.language_portuguese
import com.naveenapps.expensemanager.feature.language.resources.language_russian
import com.naveenapps.expensemanager.feature.language.resources.language_spanish
import com.naveenapps.expensemanager.feature.language.resources.language_turkish
import com.naveenapps.expensemanager.feature.language.resources.language_vietnamese
import com.naveenapps.expensemanager.feature.language.resources.system_default
import org.jetbrains.compose.resources.stringResource

/**
 * The name of this language as its own speakers write it ("Deutsch", "Español"), or "System
 * default" for the empty tag. A tag the list doesn't know is shown as it is.
 */
@Composable
fun AppLocale.displayTitle(): String = when (tag) {
    "" -> stringResource(Res.string.system_default)
    "ar" -> stringResource(Res.string.language_arabic)
    "zh" -> stringResource(Res.string.language_chinese)
    "en" -> stringResource(Res.string.language_english)
    "fr" -> stringResource(Res.string.language_french)
    "de" -> stringResource(Res.string.language_german)
    "hi" -> stringResource(Res.string.language_hindi)
    "id" -> stringResource(Res.string.language_indonesian)
    "it" -> stringResource(Res.string.language_italian)
    "ja" -> stringResource(Res.string.language_japanese)
    "ko" -> stringResource(Res.string.language_korean)
    "pl" -> stringResource(Res.string.language_polish)
    "pt" -> stringResource(Res.string.language_portuguese)
    "ru" -> stringResource(Res.string.language_russian)
    "es" -> stringResource(Res.string.language_spanish)
    "tr" -> stringResource(Res.string.language_turkish)
    "vi" -> stringResource(Res.string.language_vietnamese)
    else -> tag
}

/** The title of the Language row in Settings. */
@Composable
fun languageSettingTitle(): String = stringResource(Res.string.language)
