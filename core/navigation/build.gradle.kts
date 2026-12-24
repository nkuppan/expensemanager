plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-navigation-interface-multiplatform).
    // The navigator, its commands, the routes and applying commands to a NavController
    // (NavControllerCommands.kt) are shared (add-shared-app-shell, D4).
    id("naveenapps.plugin.kmp.library")
    kotlin("plugin.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // @Serializable routes (ExpenseManagerScreens).
            implementation(libs.kotlinx.serialization.json)
            // The commands' SharedFlow is part of Navigator's API.
            api(libs.kotlinx.coroutines.core)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            // JetBrains multiplatform Navigation 2 (androidx navigation 2.10.0 on Android).
            // NavController is part of this module's API (handleNavigationCommands); features
            // and the app shell get it from here.
            api(libs.compose.mp.navigation.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
