plugins {
    // Kotlin Multiplatform with Compose Multiplatform (OpenSpec change
    // make-dashboard-multiplatform). The view models, state, Koin module, Home's cards, the
    // customise screen and the notification centre are commonMain; the Home screen itself, the
    // reminder banner and the setup checklist (permission and widget APIs) stay in androidMain.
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
    description = "Runs Android lint (with the design-system checks) on feature:dashboard."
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
            implementation(project(":core:settings"))
            implementation(project(":feature:account"))
            implementation(project(":feature:budget"))
            implementation(project(":feature:debt"))
            implementation(project(":feature:category"))
            implementation(project(":feature:filter"))
            implementation(project(":feature:transaction"))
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
            // Home's screen, the reminder banner and the setup checklist.
            implementation(project(":core:common"))
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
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
