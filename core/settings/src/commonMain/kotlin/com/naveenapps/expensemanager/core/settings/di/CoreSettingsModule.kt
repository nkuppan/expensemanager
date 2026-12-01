package com.naveenapps.expensemanager.core.settings.di

import com.naveenapps.expensemanager.core.datastore.di.SettingsStore
import com.naveenapps.expensemanager.core.settings.data.datastore.DateTimeFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.data.datastore.NumberFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.data.repository.DateTimeFormatSettingRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.NumberFormatRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.NumberFormatSettingRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.currentLocaleNumberFormats
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatSettingRepository
import org.koin.dsl.module

/** Number and date formats, on every platform; the settings file comes from core:datastore. */
val CoreSettingsModule = module {
    single { NumberFormatSettingsDatastore(dataStore = get(SettingsStore)) }
    single<NumberFormatSettingRepository> {
        NumberFormatSettingRepositoryImpl(
            numberFormatSettingsDatastore = get(),
        )
    }
    single { DateTimeFormatSettingsDatastore(dataStore = get(SettingsStore)) }
    single<DateTimeFormatSettingRepository> { DateTimeFormatSettingRepositoryImpl(datastore = get()) }
    single<NumberFormatRepository> {
        // The current locale on every call, not the one at app start (OpenSpec change
        // make-core-settings-multiplatform, design D2).
        NumberFormatRepositoryImpl(
            numberFormatSettingRepository = get(),
            formats = ::currentLocaleNumberFormats,
        )
    }
}
