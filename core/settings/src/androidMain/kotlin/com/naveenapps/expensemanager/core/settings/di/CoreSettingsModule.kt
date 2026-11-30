package com.naveenapps.expensemanager.core.settings.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.naveenapps.expensemanager.core.settings.data.datastore.DateTimeFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.data.datastore.NumberFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.data.repository.DateTimeFormatSettingRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.NumberFormatRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.NumberFormatSettingRepositoryImpl
import com.naveenapps.expensemanager.core.settings.data.repository.currentLocaleNumberFormats
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatSettingRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private const val DATA_STORE_NAME = "expense_manager_settings"

private val Context.expenseManagerSettingsDataStore by preferencesDataStore(DATA_STORE_NAME)

val CoreSettingsModule = module {
    single { androidContext().expenseManagerSettingsDataStore }
    single {
        NumberFormatSettingsDatastore(dataStore = get())
    }
    single<NumberFormatSettingRepository> {
        NumberFormatSettingRepositoryImpl(
            numberFormatSettingsDatastore = get(),
        )
    }
    single { DateTimeFormatSettingsDatastore(dataStore = get()) }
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
