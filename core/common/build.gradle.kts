plugins {
    id("naveenapps.plugin.android.library")
    id("naveenapps.plugin.kotlin.basic")
    id("naveenapps.plugin.di")
}

android {
    namespace = "com.naveenapps.expensemanager.core.common"
}

dependencies {
    // Pure Kotlin utilities that moved out of this module (KMP: add-kmp-foundation-module).
    api(project(":core:foundation"))
    // The date/time format setting (DateTimeDisplay.kt); its types appear in this module's API.
    api(project(":core:settings"))
    // DateRangeText labels DateRangeModel (make-date-range-filter-multiplatform).
    implementation(project(":core:model"))

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)

    // DateBridgesTest (KMP groundwork C2).
    testImplementation(libs.junit4)
}
