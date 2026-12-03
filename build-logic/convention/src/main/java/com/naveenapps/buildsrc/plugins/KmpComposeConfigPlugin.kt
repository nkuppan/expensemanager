package com.naveenapps.buildsrc.plugins

import com.naveenapps.buildsrc.extensions.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `naveenapps.plugin.kmp.compose`: Compose Multiplatform for a module that already applies
 * `naveenapps.plugin.kmp.library` (OpenSpec change make-designsystem-resources-multiplatform,
 * design D1).
 *
 * - The Compose compiler (the Kotlin plugin, same version as Kotlin) and `org.jetbrains.compose`.
 * - Resources in `src/commonMain/composeResources`, read through a public generated `Res` class
 *   in `<module namespace>.resources`, so other modules (features, :app) can use them too.
 * - commonMain gets the Compose runtime and the resources library. On Android these resolve to
 *   the androidx Compose artifacts, so the app keeps a single Compose.
 */
class KmpComposeConfigPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            check(pluginManager.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
                "Apply naveenapps.plugin.kmp.library before naveenapps.plugin.kmp.compose in $path"
            }
            with(pluginManager) {
                apply(plugin = "org.jetbrains.kotlin.plugin.compose")
                apply(plugin = "org.jetbrains.compose")
            }

            val compose = extensions.getByType<ComposeExtension>()
            (compose as ExtensionAware).extensions.configure<ResourcesExtension> {
                publicResClass = true
                packageOfResClass = namespaceFromPath() + ".resources"
                generateResClass = ResourcesExtension.ResourceClassGeneration.Always
            }

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets.getByName("commonMain").dependencies {
                    implementation(libs.findLibrary("compose-mp-runtime").get())
                    // api: Res, StringResource and DrawableResource are part of the module's API (features use them).
                    api(libs.findLibrary("compose-mp-components-resources").get())
                }
            }
        }
    }

    /** Same rule as KmpLibraryConfigPlugin: `:core:designsystem` → `com.naveenapps.expensemanager.core.designsystem`. */
    private fun Project.namespaceFromPath(): String = "com.naveenapps.expensemanager" + path.replace(':', '.').replace('-', '_')
}
