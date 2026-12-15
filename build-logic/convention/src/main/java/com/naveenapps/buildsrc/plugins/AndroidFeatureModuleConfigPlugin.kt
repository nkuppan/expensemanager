package com.naveenapps.buildsrc.plugins

import com.android.build.api.dsl.LibraryExtension
import com.naveenapps.buildsrc.extensions.configureAndroid
import com.naveenapps.buildsrc.extensions.configureJacoco
import com.naveenapps.buildsrc.extensions.configureKotlinAndroid
import com.naveenapps.buildsrc.extensions.configureTestOptions
import com.naveenapps.buildsrc.extensions.libs
import kotlin.jvm.optionals.getOrNull
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

@SuppressWarnings("unused")
class AndroidFeatureModuleConfigPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply(plugin = "com.android.library")
                // No org.jetbrains.kotlin.android: AGP 9 compiles Kotlin itself (built-in Kotlin).
                apply(plugin = "jacoco")
            }

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                configureAndroid()
                configureJacoco()
                configureTestOptions(this)
                // Existing design system violations are recorded here (./gradlew updateLintBaseline)
                // so only new ones are reported. The baseline shrinks as screens move to Em* components.
                lint.baseline = file("lint-baseline.xml")
            }

            dependencies {
                add("implementation", project(":core:common"))
                add("implementation", project(":core:model"))
                add("implementation", project(":core:repository"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:navigation"))

                libs.findLibrary("kotlinx.coroutines.android").getOrNull()?.let {
                    add("implementation", it)
                }

                // Android Studio's preview renderer, debug builds only. It used to come through
                // core:designsystem's debugApi, which a multiplatform module can't declare.
                add("debugImplementation", libs.findLibrary("androidx-compose-ui-tooling").get())

                // Design system checks: RawMaterialUsage, HardcodedTextStyle, HardcodedColor, HardcodedShape.
                add("lintChecks", project(":lint-rules"))

                add("testImplementation", project(":core:testing"))
                add("androidTestImplementation", project(":core:testing"))
            }
        }
    }
}
