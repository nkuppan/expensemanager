plugins {
    // Kotlin Multiplatform with Compose Multiplatform (OpenSpec change
    // make-transaction-form-multiplatform, design D1, D9). The form and the number pad move to
    // commonMain; the list, the recurring screens and the ML Kit receipt scanner stay androidMain.
    id("naveenapps.plugin.kmp.library")
    id("naveenapps.plugin.kmp.compose")
    // AGP's KMP plugin has no lint task for the main sources (only lintAnalyzeAndroidHostTest);
    // com.android.lint adds `lint` for them, so the design-system rules keep covering this feature
    // (design D10).
    id("com.android.lint")
}

// CI and the verify commands run the root `lintDebug`, which only reaches modules that have that
// task: route it to this module's lint (design D10).
tasks.register("lintDebug") {
    group = "verification"
    description = "Runs Android lint (with the design-system checks) on feature:transaction."
    dependsOn("lint")
}

kotlin {
    // The same lint baseline the Android library had (paths now under src/androidMain).
    val androidTarget = (this as ExtensionAware).extensions.let { it.findByName("android") ?: it.findByName("androidLibrary") }
    (androidTarget as com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget).lint {
        baseline = file("lint-baseline.xml")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:repository"))
            implementation(project(":core:domain"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:navigation"))
            implementation(project(":core:settings"))
            implementation(project(":core:foundation"))
            // The transaction list's filter bar (FilterView), shared since move-transaction-list-to-common.
            implementation(project(":feature:filter"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.mp.lifecycle.runtimeCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelSavedstate)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
        }
        getByName("androidMain").dependencies {
            // What naveenapps.plugin.android.feature gave the Android library.
            implementation(project(":core:common"))
            implementation(libs.kotlinx.coroutines.android)

            // On-device OCR for receipts. The model comes from Google Play services (shared, ~260 KB in
            // the app instead of ~11 MB of bundled native code); it still runs on the phone, offline.
            implementation(libs.google.mlkit.text.recognition)
            // Receipt camera: Google's scanner UI (crop, clean-up); no CAMERA permission needed.
            implementation(libs.google.mlkit.document.scanner)
            // Checks Play services and downloads the scanner module before opening it (ReceiptScanner.kt).
            implementation(libs.google.play.services.base)

            // What naveenapps.plugin.compose and naveenapps.plugin.di gave the Android library.
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
        }
        // TransactionFormRenderTest renders the form on the iOS simulator (task 4.2).
        iosTest.dependencies {
            implementation(libs.compose.mp.ui.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
            // TransactionStringsTest reads the Compose resources on the JVM.
            implementation(libs.robolectric)
        }
    }
}

dependencies {
    // Design system lint checks (see CLAUDE.md "Design system"), as every feature module.
    add("lintChecks", project(":lint-rules"))
    // Android Studio's preview renderer, kept off the published dependencies (as core:designsystem).
    add("androidRuntimeClasspath", platform(libs.androidx.compose.bom))
    add("androidRuntimeClasspath", libs.androidx.compose.ui.tooling)
}
