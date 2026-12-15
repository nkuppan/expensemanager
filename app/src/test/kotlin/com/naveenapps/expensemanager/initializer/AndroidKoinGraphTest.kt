package com.naveenapps.expensemanager.initializer

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Every store, DAO, repository and use case resolves with the app's real Koin modules (OpenSpec
 * change wire-koin-for-ios, design D7), so moving definitions between shared and platform modules
 * can't drop one unnoticed. Activity-scoped definitions and ViewModels are left out (they need an
 * Activity or arguments).
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AndroidKoinGraphTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    // No FirebaseApp in unit tests; the repositories only need the objects.
    private val firebaseFakes = module {
        single<FirebaseRemoteConfig> { mock() }
        single<FirebaseAnalytics> { mock() }
        single<FirebaseCrashlytics> { mock() }
    }

    @After
    fun stop() {
        stopKoin()
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun storesDaosRepositoriesAndUseCasesResolve() {
        val koin = startKoin {
            androidContext(context)
            modules(appKoinModules + firebaseFakes)
        }.koin

        val rootScope = koin.scopeRegistry.rootScope.scopeQualifier
        val definitions = koin.instanceRegistry.instances.values
            .map { it.beanDefinition }
            .filter { it.scopeQualifier == rootScope }
            .filter { CHECKED_TYPES.matches(it.primaryType.simpleName.orEmpty()) }
            .distinct()

        val failures = definitions.mapNotNull { definition ->
            runCatching { koin.get<Any>(definition.primaryType, definition.qualifier) }
                .exceptionOrNull()
                ?.let { "${definition.primaryType.simpleName} ${definition.qualifier ?: ""}: $it" }
        }

        val names = definitions.map { it.primaryType.simpleName }
        assertThat(names).containsAtLeast(
            "AppCoroutineDispatchers",
            "ThemeDataStore",
            "DeviceLocalDataStore",
            "NumberFormatSettingsDatastore",
            "AccountDao",
            "AccountRepository",
            "NumberFormatRepository",
            "AddAccountUseCase",
            "GetPreloadStatusUseCase",
        )
        assertThat(failures).isEmpty()
    }

    private companion object {
        val CHECKED_TYPES = Regex(".*(DataStore|Datastore|Dao|Repository|UseCase)|AppCoroutineDispatchers|ExpenseManagerDatabase")
    }
}
