package com.naveenapps.expensemanager.core.network

import com.naveenapps.expensemanager.core.model.CurrencyApiProfile
import com.naveenapps.expensemanager.core.repository.ExchangeRateApi

internal class ExchangeRateApiImpl(
    private val service: ExchangeRateApiService,
) : ExchangeRateApi {

    override suspend fun getLatestRates(
        profile: CurrencyApiProfile,
        baseCurrencyCode: String,
    ): Map<String, Double> {
        val adapter = ExchangeRateProviderAdapters.forPreset(profile.preset)
        val response = service.getLatestRates(
            url = adapter.buildUrl(profile, baseCurrencyCode),
            headers = adapter.buildHeaders(profile),
            query = adapter.buildQuery(profile),
        )
        val body = response.body()
        check(response.isSuccessful && body != null) {
            "Exchange rate request failed: ${response.code()} ${response.message()}"
        }
        return adapter.parseRates(body, baseCurrencyCode)
    }
}
