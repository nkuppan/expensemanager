package com.naveenapps.expensemanager.core.settings

import com.naveenapps.expensemanager.core.settings.data.repository.LocaleNumberFormats
import com.naveenapps.expensemanager.core.settings.data.repository.NSLocaleNumberFormats
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSLocale
import platform.Foundation.NSTemporaryDirectory

actual fun localeFormatsFor(tag: String): LocaleNumberFormats = NSLocaleNumberFormats(NSLocale(localeIdentifier = tag.replace('-', '_')))

@OptIn(ExperimentalForeignApi::class)
actual fun newTempDataStorePath(): String {
    val folder = NSTemporaryDirectory().trimEnd('/') + "/settings-" + Uuid.random().toString()
    NSFileManager.defaultManager.createDirectoryAtPath(folder, withIntermediateDirectories = true, attributes = null, error = null)
    return "$folder/test.preferences_pb"
}
