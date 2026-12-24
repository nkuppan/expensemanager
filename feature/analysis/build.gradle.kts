plugins {
    // Kotlin Multiplatform with Compose Multiplatform (OpenSpec change
    // make-analysis-multiplatform). The view model, state, period-comparison mapper and Koin module are
    // commonMain; the screens (Vico charts, feature:category's chart items) and previews stay in androidMain.
    id("naveenapps.plugin.kmp.library")
    id("naveenapps.plugin.kmp.compose")
    // AGP's KMP plugin has no lint task for the main sources; com.android.lint adds `lint` for
    // them, so the design-system rules keep covering this feature (as feature:transaction).
    id("com.android.lint")
}

// CI and the verify commands run the root `lintDebug`, which only reaches modules that have that
// task: route it to this module's lint.
tasks.register("lintDebug") {
    group = "verification"
    description = "Runs Android lint (with the design-system checks) on feature:analysis."
    dependsOn("lint")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:repository"))
            implementation(project(":core:navigation"))
            implementation(project(":core:foundation"))
            // The screens are shared since OpenSpec change move-analysis-to-common.
            implementation(project(":core:settings"))
            implementation(project(":feature:filter"))
            implementation(project(":feature:category"))
            implementation(project(":feature:transaction"))
            // Vico 3 (Compose Multiplatform): the compose artifact holds the whole chart API;
            // compose-m3 maps the app's Material 3 colours onto the chart (rememberM3VicoTheme).
            implementation(libs.vico.compose)
            implementation(libs.vico.compose.m3)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.mp.lifecycle.runtimeCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelSavedstate)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
        }
        getByName("androidMain").dependencies {
            // What naveenapps.plugin.android.feature, .compose and .di gave the Android library.
            implementation(libs.kotlinx.coroutines.android)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
            // The compact axis numbers and month labels (core:common's formatters).
            implementation(project(":core:common"))
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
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
