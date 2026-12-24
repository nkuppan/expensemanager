package com.naveenapps.expensemanager.feature.about.licenses

/** The open source libraries in the app and their licences. */
interface OpenSourceLicensesRepository {
    suspend fun getLicenses(): List<OpenSourceLicense>

    suspend fun findLicense(name: String): OpenSourceLicense? = getLicenses().find { it.name == name }
}
