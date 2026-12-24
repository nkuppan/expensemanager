plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-navigation-interface-multiplatform).
    // The navigator, its commands and the routes are shared; applying commands to a NavController
    // is androidMain (NavControllerCommands.kt).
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
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            // Came through com.naveenapps:designsystem until 1.4.36; NavController is part of this
            // module's Android API (handleNavigationCommands), and features get it from here.
            api(libs.androidx.navigation.compose)
        }
    }
}
