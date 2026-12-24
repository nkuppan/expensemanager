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
        // The theme and Em* components are shared code (OpenSpec change
        // move-designsystem-components-to-common, design D3). On Android these resolve to the
        // androidx artifacts below; api because features use them through this module.
        commonMain.dependencies {
            // emColorOf takes AmountTone and BudgetStatus; TransactionItem takes Amount and TransactionType.
            implementation(project(":core:model"))
            api(libs.compose.mp.foundation)
            api(libs.compose.mp.ui)
            api(libs.compose.mp.animation)
            // On Android it would ask for androidx material3 1.5.0-alpha22; settings.gradle.kts
            // (PinAndroidMaterial3Rule) removes that, so Android keeps 1.4.0 (design D4).
            api(libs.compose.mp.material3)
            api(libs.compose.mp.material.iconsExtended)
            // The remaining components (OpenSpec change move-remaining-designsystem-components-to-common,
            // design D3, D5): start-of-day and current month/year helpers, photos through Coil 3,
            // ObserveAsEvents and the icon picker's ViewModel on the multiplatform lifecycle and Koin.
            implementation(project(":core:foundation"))
            // TransactionItem's day in the user's date format (OpenSpec change make-date-time-display-text-multiplatform).
            implementation(project(":core:settings"))
            implementation(libs.coil.compose)
            implementation(libs.compose.mp.lifecycle.runtimeCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelCompose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
            // Category donut (PieChartView). Vico 3's compose artifact is Compose Multiplatform
            // (OpenSpec change move-category-transactions-to-common).
            implementation(libs.vico.compose)
        }
        // BackHandler's iOS actual (OpenSpec change move-remaining-designsystem-components-to-common,
        // design D5). Android keeps the activity's OnBackPressedDispatcher, so it isn't added there.
        iosMain.dependencies {
            implementation(libs.compose.mp.navigationevent.compose)
        }
        // DesignSystemGalleryRenderTest renders the galleries on the iOS simulator (design D6).
        iosTest.dependencies {
            implementation(libs.compose.mp.ui.test)
        }
        getByName("androidMain").dependencies {
            implementation(project(":core:common"))
            api(libs.accompanist.permissions)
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

// Android stays on the stable Material 3 (design D4): CMP's material3 1.12.0-alpha03 asks for
// androidx material3 1.5.0-alpha22 on Android. PinAndroidMaterial3Rule (settings.gradle.kts)
// removes that edge; this strict constraint guards it: it reaches every module that uses this one (features, :app), and if
// anything else pulls a newer material3 the build fails instead of silently shipping it. Shared
// code compiled for Android can only use 1.4 APIs. Lift both when CMP's material3 maps to a
// stable androidx release.
dependencies {
    constraints {
        add("androidMainApi", "androidx.compose.material3:material3") {
            version { strictly(libs.versions.material3.get()) }
            because("The Play app ships the BOM's stable Material 3, not CMP's alpha")
        }
    }
}

// Android Studio's preview renderer, kept off the published dependencies (it would put
// PreviewActivity into the release app).
dependencies {
    add("androidRuntimeClasspath", platform(libs.androidx.compose.bom))
    add("androidRuntimeClasspath", libs.androidx.compose.ui.tooling)
}
