package com.naveenapps.expensemanager.initializer

import android.content.Context
import androidx.startup.Initializer
import com.naveenapps.expensemanager.core.data.di.ActivityModule
import com.naveenapps.expensemanager.core.data.di.AppModule
import com.naveenapps.expensemanager.core.data.di.DispatcherModule
import com.naveenapps.expensemanager.core.data.di.RepositoryModule
import com.naveenapps.expensemanager.core.database.di.DatabaseModule
import com.naveenapps.expensemanager.core.datastore.di.DatastoreModule
import com.naveenapps.expensemanager.core.domain.usecase.di.UseCaseModule
import com.naveenapps.expensemanager.core.navigation.NavigationModule
import com.naveenapps.expensemanager.core.network.di.NetworkModule
import com.naveenapps.expensemanager.core.notification.NotificationModule
import com.naveenapps.expensemanager.di.AnalyticsModule
import com.naveenapps.expensemanager.di.ViewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

/** The app's Koin modules, in load order (also started by StoreFilesTest and AndroidKoinGraphTest). */
internal val appKoinModules: List<Module> = listOf(
    AppModule,
    ActivityModule,
    DispatcherModule,
    DatastoreModule,
    NetworkModule,
    RepositoryModule,
    UseCaseModule,
    DatabaseModule,
    NavigationModule,
    ViewModelModule,
    NotificationModule,
    AnalyticsModule,
)

class KoinInitializer : Initializer<KoinApplication> {
    override fun create(context: Context): KoinApplication = startKoin {
        androidLogger()
        androidContext(context)
        modules(appKoinModules)
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> = emptyList()
}
