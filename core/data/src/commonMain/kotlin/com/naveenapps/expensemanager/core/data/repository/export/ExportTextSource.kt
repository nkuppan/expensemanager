package com.naveenapps.expensemanager.core.data.repository.export

/**
 * Loads an [ExportText] for the current language (OpenSpec change add-ios-export). iOS reads its
 * labels from Compose resources, which load asynchronously, so the texts are read once per export.
 */
fun interface ExportTextSource {
    suspend fun load(): ExportText
}
