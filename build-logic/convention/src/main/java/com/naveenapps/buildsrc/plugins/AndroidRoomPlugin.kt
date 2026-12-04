package com.naveenapps.buildsrc.plugins

import androidx.room3.gradle.RoomExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.DeviceTest
import com.android.build.api.variant.HasDeviceTests
import com.naveenapps.buildsrc.extensions.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * `naveenapps.plugin.room`: Room 3 (androidx.room3) with KSP (OpenSpec change
 * make-core-database-multiplatform, design D3). The Room Gradle plugin exports the schemas to
 * `<module>/schemas` (`<database class>/<version>.json`) and copies them into the instrumented
 * tests' assets for `MigrationTestHelper`.
 *
 * - In a Kotlin Multiplatform module (apply after `naveenapps.plugin.kmp.library`): the runtime in
 *   `commonMain`, the compiler for the Android and both iOS targets, and `-lsqlite3` for iOS
 *   binaries (NativeSQLiteDriver uses the system SQLite, design D6).
 * - In an Android-only module: the runtime in `implementation`, the compiler in `ksp`.
 */
class AndroidRoomPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.devtools.ksp")
                apply("androidx.room3")
            }
            extensions.configure<RoomExtension> {
                schemaDirectory("$projectDir/schemas")
            }
            val runtime = libs.findLibrary("room3.runtime").get()
            val compiler = libs.findLibrary("room3.compiler").get()
            if (pluginManager.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
                extensions.configure<KotlinMultiplatformExtension> {
                    sourceSets.getByName("commonMain").dependencies {
                        implementation(runtime.get())
                    }
                    // AGP's KMP plugin has Android resources (and with them assets) off by default,
                    // so the device tests get no assets for the schemas below (design D8).
                    if (file("src/androidDeviceTest").exists()) {
                        val android = (this as ExtensionAware).extensions.let { it.findByName("android") ?: it.findByName("androidLibrary") }
                        checkNotNull(android as? KotlinMultiplatformAndroidLibraryTarget) {
                            "naveenapps.plugin.room: apply it after naveenapps.plugin.kmp.library"
                        }.androidResources {
                            enable = true
                        }
                    }
                    targets.withType<KotlinNativeTarget>().configureEach {
                        binaries.configureEach {
                            linkerOpts("-lsqlite3")
                        }
                    }
                }
                dependencies {
                    add("kspAndroid", compiler)
                    add("kspIosArm64", compiler)
                    add("kspIosSimulatorArm64", compiler)
                }
                addSchemasToDeviceTestAssets()
            } else {
                dependencies {
                    add("implementation", runtime)
                    add("ksp", compiler)
                }
            }
        }
    }

    /**
     * The Room plugin copies the schemas into the assets of a classic `androidTest` component, but
     * not into the device tests of AGP's KMP library plugin, so `MigrationTestHelper` can't find
     * them there. Add the schema directory to those assets (design D8):
     * `assets/<database class>/<version>.json`, the layout the helper reads.
     */
    private fun Project.addSchemasToDeviceTestAssets() {
        val schemas = "$projectDir/schemas"
        extensions.getByType(AndroidComponentsExtension::class.java).onVariants { variant ->
            val deviceTests = when (val tests: Any? = (variant as? HasDeviceTests)?.deviceTests) {
                is Map<*, *> -> tests.values.filterIsInstance<DeviceTest>()
                is Iterable<*> -> tests.filterIsInstance<DeviceTest>()
                else -> emptyList()
            }
            if (deviceTests.isEmpty() && file("src/androidDeviceTest").exists()) {
                logger.warn("naveenapps.plugin.room: no device test component found on ${variant.name}; Room schemas not added to its assets")
            }
            deviceTests.forEach { deviceTest ->
                val assets = deviceTest.sources.assets
                if (assets == null) {
                    logger.warn("naveenapps.plugin.room: device test ${deviceTest.name} has no assets; Room schemas not added")
                } else {
                    assets.addStaticSourceDirectory(schemas)
                }
            }
        }
    }
}
