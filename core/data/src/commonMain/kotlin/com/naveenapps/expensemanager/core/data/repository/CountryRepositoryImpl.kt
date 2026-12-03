package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.dto.CountriesResponseDto
import com.naveenapps.expensemanager.core.data.mappers.toDomainModel
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Country
import com.naveenapps.expensemanager.core.repository.CountryRepository
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * The bundled country list, decoded from countries.json on every platform. [readJson] supplies the
 * text: Android reads the asset, iOS the constant generated from the same file (OpenSpec change
 * add-ios-platform-repositories, design D1). An unreadable file gives an empty list, as before.
 */
class CountryRepositoryImpl(
    private val json: Json,
    private val dispatchers: AppCoroutineDispatchers,
    private val readJson: suspend () -> String?,
) : CountryRepository {

    override suspend fun readCountries(): List<Country> = withContext(dispatchers.io) {
        return@withContext readJson()
            ?.let { jsonString ->
                runCatching { decodeCountries(json, jsonString) }
                    .getOrNull()
                    ?.counties
                    ?.mapNotNull { it.toDomainModel() }
            } ?: emptyList()
    }
}

/** The bundled countries.json as DTOs (kotlinx.serialization; it replaced Gson, same JSON names). */
internal fun decodeCountries(json: Json, text: String): CountriesResponseDto = json.decodeFromString(text)
