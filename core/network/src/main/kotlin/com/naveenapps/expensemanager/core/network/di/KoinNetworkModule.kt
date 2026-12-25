package com.naveenapps.expensemanager.core.network.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.naveenapps.expensemanager.core.network.ExchangeRateApiImpl
import com.naveenapps.expensemanager.core.network.ExchangeRateApiService
import com.naveenapps.expensemanager.core.repository.ExchangeRateApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit

private const val PLACEHOLDER_BASE_URL = "https://expensemanager.invalid/"

val NetworkModule = module {
    // No request logging: some providers take the user's API key in the URL.
    single { OkHttpClient() }
    single {
        // Local, not a Koin definition: the app already has a shared Json, and a second one of the
        // same type would silently replace it.
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
        Retrofit.Builder()
            .baseUrl(PLACEHOLDER_BASE_URL)
            .client(get())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ExchangeRateApiService::class.java)
    }
    single<ExchangeRateApi> { ExchangeRateApiImpl(get()) }
}
