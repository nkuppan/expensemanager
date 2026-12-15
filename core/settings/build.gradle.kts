plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-core-settings-multiplatform).
    id("naveenapps.plugin.kmp.library")
}

// Number formatting shared by every platform: the setting, its store and the formatting rules are
// commonMain, with the Koin module (the file comes from core:datastore's SettingsStore); androidMain
// keeps the java.text symbols, iosMain the NSNumberFormatter symbols.
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.dataStore.preference.core)
            implementation(libs.kotlinx.coroutines.core)
            // Date and time display text (OpenSpec change make-date-time-display-text-multiplatform).
            implementation(libs.kotlinx.datetime)
            // The SettingsStore qualifier and the shared Koin module (OpenSpec change wire-koin-for-ios).
            implementation(project(":core:datastore"))
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            implementation(libs.kotlinx.coroutines.android)
        }
    }
}
