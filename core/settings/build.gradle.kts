plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-core-settings-multiplatform).
    id("naveenapps.plugin.kmp.library")
}

// Number formatting shared by every platform: the setting, its store and the formatting rules are
// commonMain; androidMain keeps the Koin module (the expense_manager_settings file, see the backup
// rules in :app) and the java.text symbols, iosMain the NSNumberFormatter symbols.
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.dataStore.preference.core)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            // Context.preferencesDataStore and Koin's androidContext().
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.dataStore.preference)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.android)
        }
        // createDataStore: the settings file under Application Support/datastore/, like the other stores.
        // The iosMain accessor, not getByName: the default hierarchy creates iosMain after this block runs.
        iosMain.dependencies {
            implementation(project(":core:datastore"))
        }
    }
}
