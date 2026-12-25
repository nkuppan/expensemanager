plugins {
    id("naveenapps.plugin.android.feature")
    id("naveenapps.plugin.kotlin.basic")
    id("naveenapps.plugin.compose")
    id("naveenapps.plugin.di")
}

android {
    namespace = "com.naveenapps.expensemanager.feature.settings"
}

dependencies {
    // Google's authorization dialog for the optional Drive backup (an Activity-bound consent flow).
    implementation(libs.google.play.services.auth)
    implementation(project(":feature:export"))
    implementation(project(":feature:filter"))
    implementation(project(":feature:reminder"))
    implementation(project(":feature:theme"))
    implementation(project(":feature:language"))
    implementation(project(":feature:about"))
    implementation(project(":feature:country"))
}
