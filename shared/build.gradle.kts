plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change add-ios-smoke-app).
    id("naveenapps.plugin.kmp.library")
}

// The one framework the iOS app links. It holds only Swift-facing entry points that delegate to
// the shared modules (plain values in and out, no default arguments); no business logic here.
// On iOS it also starts the Koin graph of the shared data layer (SharedApp).
// No Android module depends on it.
kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            // Linked into the app binary: nothing to embed or sign at run time.
            isStatic = true
        }
        // The data layer's NativeSQLiteDriver uses the system SQLite: the framework and the test
        // binary need -lsqlite3 (as core:database and core:data).
        target.binaries.configureEach {
            linkerOpts("-lsqlite3")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:model"))
        }
        // The iOS Koin graph over the shared data layer (OpenSpec change wire-koin-for-ios):
        // SharedApp starts it, SmokeData is the Swift-facing facade.
        // The iosMain accessor, not getByName: the default hierarchy creates iosMain after this block runs.
        iosMain.dependencies {
            implementation(project(":core:foundation"))
            implementation(project(":core:repository"))
            implementation(project(":core:data"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
            implementation(project(":core:settings"))
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
        }
        iosTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
