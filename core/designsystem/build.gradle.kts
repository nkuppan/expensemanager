plugins {
    // Kotlin Multiplatform with Compose Multiplatform resources (OpenSpec change
    // make-designsystem-resources-multiplatform, design D1/D2). The Kotlin is still all in
    // androidMain; the next change moves the components to commonMain.
    id("naveenapps.plugin.kmp.library")
    id("naveenapps.plugin.kmp.compose")
}

// Screenshot tests of the design system gallery (ComponentGalleryScreenshotTest):
//   record:  ./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.record=true
//   verify:  ./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true
// Images live in core/designsystem/src/androidHostTest/screenshots and are committed.
// Re-record them in the same change as any component or token change (they must match the
// committed code, or CI's design-system job fails).
val roborazziModes = listOf("roborazzi.test.record", "roborazzi.test.verify", "roborazzi.test.compare")
    .associateWith { providers.gradleProperty(it) }

tasks.withType<Test>().configureEach {
    roborazziModes.forEach { (key, value) -> value.orNull?.let { systemProperty(key, it) } }
    // The gallery is 1233 x 8351 px; when an image differs, Roborazzi builds a 3x-wide compare
    // image on top of the decoded originals. Gradle's default 512 MB test heap runs out there and
    // reports OutOfMemoryError for the remaining tests instead of their real result.
    maxHeapSize = "2g"
}

kotlin {
    sourceSets {
        getByName("androidMain").dependencies {
            implementation(project(":core:common"))
            // TransactionItem (shared transaction row) takes Amount and TransactionType.
            implementation(project(":core:model"))
            api(libs.accompanist.permissions)
            // Category donut (PieChartView); Vico replaced MPAndroidChart.
            implementation(libs.vico.compose)
            implementation(libs.coil.compose)
            // What com.naveenapps:designsystem exported to every module that uses this one, before
            // its theme moved here (make-designsystem-resources-multiplatform, design D4).
            api(libs.androidx.compose.material3)
            api(libs.androidx.compose.foundation)
            api(libs.androidx.compose.animation)
            api(libs.androidx.compose.ui.util)
            api(libs.androidx.compose.material.iconsExtended)
            // WindowCompat for the system bars (BaseTheme).
            implementation(libs.androidx.core.ktx)
            // What naveenapps.plugin.compose and naveenapps.plugin.di gave the Android library.
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
            // @Preview, here and in the features (it came with debugApi(ui-tooling) before).
            api(libs.androidx.compose.ui.tooling.preview)
        }
        // EmIconNamesTest checks the default data's icons (JVM and iOS simulator).
        commonTest.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:model"))
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.robolectric)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
        }
    }
}

// Android Studio's preview renderer, kept off the published dependencies (it would put
// PreviewActivity into the release app).
dependencies {
    add("androidRuntimeClasspath", platform(libs.androidx.compose.bom))
    add("androidRuntimeClasspath", libs.androidx.compose.ui.tooling)
}
