plugins {
    // Kotlin Multiplatform: Android + iOS; the one framework the iOS app links (OpenSpec change add-ios-app).
    id("naveenapps.plugin.kmp.library")
    // The shared Compose app (SharedScreens.app()).
    id("naveenapps.plugin.kmp.compose")
    // The iOS app's open-source licences: collects this framework's dependencies (OpenSpec change
    // add-ios-open-source-licences). Exported by hand when dependencies change:
    // ./gradlew :shared:exportLibraryDefinitions
    // Unfiltered (decided 23 Dec): the plugin finds no iOS-only variant here, so the list is every
    // target's libraries, a few Android-only ones included.
    alias(libs.plugins.aboutlibraries)
}

aboutLibraries {
    export {
        // Read by feature:about on iOS (IosLicensesRepository); Android keeps Google's oss-licenses.
        outputFile = rootProject.file("feature/about/src/iosMain/composeResources/files/aboutlibraries.json")
        prettyPrint = true
    }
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
        // SharedApp starts it.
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
            // TransactionFormController: the shared form, its theme and the navigator it closes on
            // (OpenSpec change make-transaction-form-multiplatform, design D8).
            implementation(project(":feature:transaction"))
            // The country and currency pickers' view models (OpenSpec change make-country-and-currency-multiplatform).
            implementation(project(":feature:country"))
            implementation(project(":feature:currency"))
            implementation(project(":core:navigation"))
            implementation(project(":core:notification"))
            implementation(project(":core:designsystem"))
            implementation(libs.koin.compose.viewmodel)
            // The shared app shell and the view models of its screens (OpenSpec change
            // add-shared-app-shell, D7).
            implementation(project(":appshell"))
            implementation(project(":feature:about"))
            implementation(project(":feature:account"))
            implementation(project(":feature:analysis"))
            implementation(project(":feature:budget"))
            implementation(project(":feature:category"))
            implementation(project(":feature:dashboard"))
            implementation(project(":feature:debt"))
            implementation(project(":feature:filter"))
            implementation(project(":feature:language"))
            implementation(project(":feature:settings"))
            implementation(project(":feature:tag"))
            implementation(project(":feature:theme"))
            implementation(project(":feature:reminder"))
            implementation(project(":feature:onboarding"))
            implementation(project(":feature:export"))
        }
        iosTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            // IosKoinGraphTest resolves the form's ViewModel with a SavedStateHandle.
            implementation(libs.compose.mp.lifecycle.viewmodelSavedstate)
            implementation(libs.compose.mp.lifecycle.viewmodelCompose)
        }
    }
}
