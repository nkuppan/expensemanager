package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.CurrencyApiProfile

/** The network side of exchange rates; each platform provides its own (Android: core:network). */
interface ExchangeRateApi {
    /**
     * Fetches the latest rates from [baseCurrencyCode] to every other currency the provider
     * supports, using the user-supplied [profile] (base URL, preset, API key). Returns a map of
     * ISO 4217 code -> rate. Throws on network/parse failure; callers decide the offline fallback.
     */
    suspend fun getLatestRates(
        profile: CurrencyApiProfile,
        baseCurrencyCode: String,
    ): Map<String, Double>
}
