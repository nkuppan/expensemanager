package com.naveenapps.expensemanager.core.settings

import com.naveenapps.expensemanager.core.settings.data.repository.JavaLocaleNumberFormats
import com.naveenapps.expensemanager.core.settings.data.repository.LocaleNumberFormats
import java.io.File
import java.nio.file.Files
import java.util.Locale

actual fun localeFormatsFor(tag: String): LocaleNumberFormats = JavaLocaleNumberFormats(Locale.forLanguageTag(tag))

actual fun newTempDataStorePath(): String = File(Files.createTempDirectory("datastore").toFile(), "test.preferences_pb").path
