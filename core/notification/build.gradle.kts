plugins {
    // Kotlin Multiplatform (OpenSpec change add-ios-notifications, task 1.1): the notification
    // texts and, next, the shared planner are commonMain; WorkManager, the alarm, the receivers and
    // Android's notification channels stay androidMain.
    id("naveenapps.plugin.kmp.library")
    id("naveenapps.plugin.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:repository"))
            implementation(project(":core:domain"))
            implementation(project(":core:foundation"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            // What naveenapps.plugin.android.library, .kotlin.basic and .di gave the Android library.
            implementation(project(":core:common"))
            implementation(project(":core:datastore"))
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.work.ktx)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
            implementation(libs.koin.android.work.manager)
        }
        iosMain.dependencies {
            // The built-in category names in the upcoming heads-up (categoryNameText).
            implementation(project(":core:designsystem"))
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
            // core:testing takes the Compose BOM as implementation, so its Compose test artifacts
            // need the BOM here too (as core:domain).
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
        }
    }
}
