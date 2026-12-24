package com.naveenapps.expensemanager.feature.about.licenses

import com.mikepenz.aboutlibraries.Libs
import com.naveenapps.expensemanager.feature.about.resources.Res
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The iOS app's libraries and licences, from the file AboutLibraries exports for the iOS framework
 * (`:shared:exportLibraryDefinitions`, OpenSpec change add-ios-open-source-licences). Each library
 * shows its licence text, or the licence's link when the file has no text. Read once.
 */
internal class IosLicensesRepository : OpenSourceLicensesRepository {

    private val mutex = Mutex()
    private var cache: List<OpenSourceLicense>? = null

    override suspend fun getLicenses(): List<OpenSourceLicense> = mutex.withLock {
        cache ?: load().also { cache = it }
    }

    private suspend fun load(): List<OpenSourceLicense> = runCatching {
        val json = Res.readBytes("files/aboutlibraries.json").decodeToString()
        Libs.Builder().withJson(json).build().libraries.map { library ->
            val license = library.licenses.firstOrNull()
            val text = license?.licenseContent?.takeIf { it.isNotBlank() }
                ?: license?.url
                ?: license?.name
                ?: ""
            OpenSourceLicense(name = library.name, text = text)
        }.sortedBy { it.name.lowercase() }
    }.getOrDefault(emptyList())
}
