package com.naveenapps.expensemanager.core.data.di

import com.naveenapps.expensemanager.core.data.repository.COUNTRIES_JSON
import com.naveenapps.expensemanager.core.data.repository.CalendarWeeksRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CountryRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.IosDevicePropertyRepository
import com.naveenapps.expensemanager.core.data.repository.iosWeekRules
import com.naveenapps.expensemanager.core.repository.CalendarWeeksRepository
import com.naveenapps.expensemanager.core.repository.CountryRepository
import com.naveenapps.expensemanager.core.repository.DevicePropertyRepository
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * The repositories iOS implements itself (OpenSpec change add-ios-platform-repositories, design
 * D4): countries from the generated constant, week counts with NSCalendar's rules, device details.
 */
val IosRepositoryModule = module {
    // Unknown keys are ignored, as on Android (AppModule).
    single { Json { ignoreUnknownKeys = true } }
    single<CountryRepository> {
        CountryRepositoryImpl(
            json = get(),
            dispatchers = get(),
            readJson = { COUNTRIES_JSON },
        )
    }
    single<CalendarWeeksRepository> { CalendarWeeksRepositoryImpl(rules = { iosWeekRules() }) }
    single<DevicePropertyRepository> { IosDevicePropertyRepository() }
}
