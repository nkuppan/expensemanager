pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

/**
 * Keeps the Play app on the stable Material 3 (OpenSpec change
 * move-designsystem-components-to-common, design D4). Compose Multiplatform's material3
 * (1.12.0-alpha03) reaches Android through `material3-android`, which only depends on androidx
 * material3 1.5.0-alpha22. This removes that dependency; core:designsystem declares androidx
 * material3 itself (the catalog's `material3`, 1.4.0) and guards it with a strict constraint.
 * An `exclude` can't do this: it doesn't follow the module's redirect to `material3-android`.
 * Remove when CMP's material3 maps to a stable androidx release.
 */
abstract class PinAndroidMaterial3Rule : ComponentMetadataRule {
    override fun execute(context: ComponentMetadataContext) {
        context.details.allVariants {
            withDependencies {
                removeAll { it.group == "androidx.compose.material3" && it.name == "material3" }
            }
        }
    }
}

dependencyResolutionManagement {
    components {
        withModule("org.jetbrains.compose.material3:material3-android", PinAndroidMaterial3Rule::class.java)
    }
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = java.net.URI("https://jitpack.io") }
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
    }
}

rootProject.name = "expensemanager"

include(":app")
include(":macrobenchmark")

include(":core:common")
include(":core:data")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:domain")
include(":core:foundation")
include(":core:model")
include(":core:navigation")
include(":core:notification")
include(":core:repository")
include(":core:testing")

include(":feature:account")
include(":feature:analysis")
include(":feature:budget")
include(":feature:debt")
include(":feature:category")
include(":feature:country")
include(":feature:currency")
include(":feature:dashboard")
include(":feature:filter")
include(":feature:export")
include(":feature:language")
include(":feature:onboarding")
include(":feature:reminder")
include(":feature:settings")
include(":feature:tag")
include(":feature:theme")
include(":feature:transaction")
include(":feature:about")
include(":appshell")
include(":core:settings")

include(":lint-rules")

// Umbrella module: the one iOS framework ("Shared") the iOS app links (OpenSpec change add-ios-smoke-app).
include(":shared")
