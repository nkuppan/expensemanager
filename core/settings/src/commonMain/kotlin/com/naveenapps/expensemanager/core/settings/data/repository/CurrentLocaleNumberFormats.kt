package com.naveenapps.expensemanager.core.settings.data.repository

/** The formats of the locale that is current now, looked up on every call. */
internal expect fun currentLocaleNumberFormats(): LocaleNumberFormats
