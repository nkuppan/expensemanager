plugins {
    // Kotlin Multiplatform with Compose Multiplatform (OpenSpec change
    // make-export-multiplatform). The layout, state and view model are commonMain;
    // the file picker, FileProvider sharing and previews are androidMain.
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
    description = "Runs Android lint (with the design-system checks) on feature:export."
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
            implementation(project(":feature:account"))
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
            // What naveenapps.plugin.android.feature, .compose and .di gave the Android library.
            implementation(libs.kotlinx.coroutines.android)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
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
