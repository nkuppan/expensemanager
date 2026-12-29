plugins {
    // The shared app shell (OpenSpec change add-shared-app-shell): App(), the NavHost with every
    // route whose screen is shared, Home's bottom bar and tabs, screen-view analytics. Android
    // (:app) and iOS (:shared) host it and supply the routes and tabs that are still platform code.
    id("naveenapps.plugin.kmp.library")
    id("naveenapps.plugin.kmp.compose")
    // AGP's KMP plugin has no lint task for the main sources; com.android.lint adds `lint` for
    // them, so the design-system rules cover the shell (as the feature modules).
    id("com.android.lint")
}

tasks.register("lintDebug") {
    group = "verification"
    description = "Runs Android lint (with the design-system checks) on :appshell."
    dependsOn("lint")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:navigation"))
            api(project(":core:repository"))
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            // The demo data seeder empties the database first (debug builds only).
            implementation(project(":core:database"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:foundation"))
            implementation(project(":core:settings"))
            implementation(project(":feature:about"))
            implementation(project(":feature:account"))
            implementation(project(":feature:analysis"))
            implementation(project(":feature:reminder"))
            implementation(project(":feature:onboarding"))
            implementation(project(":feature:export"))
            implementation(project(":feature:budget"))
            implementation(project(":feature:category"))
            implementation(project(":feature:currency"))
            implementation(project(":feature:dashboard"))
            implementation(project(":feature:debt"))
            implementation(project(":feature:settings"))
            implementation(project(":feature:tag"))
            implementation(project(":feature:transaction"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.mp.lifecycle.runtimeCompose)
            implementation(libs.compose.mp.lifecycle.viewmodelCompose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
        }
        getByName("androidMain").dependencies {
            implementation(libs.kotlinx.coroutines.android)
            // The demo data seeder reads the in-app language (AppCompatDelegate).
            implementation(libs.androidx.appcompat)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:testing"))
        }
    }
}

dependencies {
    add("lintChecks", project(":lint-rules"))
}
