import com.github.triplet.gradle.androidpublisher.ReleaseStatus
import com.google.firebase.appdistribution.gradle.firebaseAppDistribution
import java.io.FileInputStream
import java.util.Locale
import java.util.Properties

plugins {
    id("naveenapps.plugin.android.app")
    id("com.google.android.gms.oss-licenses-plugin")
    id("naveenapps.plugin.kotlin.basic")
    id("naveenapps.plugin.compose")
    id("naveenapps.plugin.di")
    id("com.github.triplet.play")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("com.google.firebase.appdistribution")
    alias(libs.plugins.compose.compiler)
}


val keysFolderPath: String =
    if (File("${rootDir.absolutePath}/keys/credentials.properties").exists()) {
        "${rootDir.absolutePath}/keys"
    } else {
        rootDir.absolutePath
    }

fun getCredentialsFile(): File {
    val credentialFilePath = "$keysFolderPath/credentials.properties"
    return File(credentialFilePath)
}

fun getKeystoreFile(): File {
    val keystoreFilePath = "$keysFolderPath/android_keystore.jks"
    return File(keystoreFilePath)
}

fun getPlayStorePublisherFile(): File {
    val playStorePublisherFile = "$keysFolderPath/play_publish.json"
    return File(playStorePublisherFile)
}

fun getFirebasePublisherFile(): File {
    val firebasePublishJson = "$keysFolderPath/firebase_distribution_service_account.json"
    return File(firebasePublishJson)
}

val credentials = getCredentialsFile()
val keystore = getKeystoreFile()
if (credentials.exists() && keystore.exists()) {
    println("----- Both Keystore & Credentials available -----")
    println("----- ${credentials.absolutePath} -----")
    val properties = Properties().apply {
        load(FileInputStream(credentials))
    }

    android {
        signingConfigs {
            create("release") {
                keyAlias = properties.getProperty("KEY_ALIAS")
                storePassword = properties.getProperty("KEY_STORE_PASSWORD")
                keyPassword = properties.getProperty("KEY_PASSWORD")
                storeFile = keystore
            }
        }
    }
} else {
    println("----- Credentials not available -----")
}

val playStorePublisher = getPlayStorePublisherFile()
if (playStorePublisher.exists()) {
    println("----- Play Store Publisher available -----")
    println("----- ${playStorePublisher.absolutePath} -----")
    val track = System.getenv()["PLAYSTORE_TRACK"]
    val status = System.getenv()["PLAYSTORE_RELEASE_STATUS"]?.uppercase()
    println("----- ENV: $track & $status -----")
    val playStoreTrack = track ?: "beta"
    val playStoreReleaseStatus =
        runCatching { ReleaseStatus.valueOf(status!!) }.getOrNull() ?: ReleaseStatus.DRAFT

    println("----- $playStoreTrack & $playStoreReleaseStatus-----")

    android {
        play {
            this.serviceAccountCredentials.set(playStorePublisher)
            this.track.set(playStoreTrack)
            this.releaseStatus.set(playStoreReleaseStatus)
            println(this.serviceAccountCredentials.get().asFile.absolutePath)
        }
    }
} else {
    println("----- Publisher not available -----")
}

val firebasePublisher = getFirebasePublisherFile()
if (firebasePublisher.exists()) {
    println("----- Firebase Distribution Publisher available -----")
    println("----- ${firebasePublisher.absolutePath} -----")
    var firebaseDistGroups = System.getenv()["FIREBASE_DISTRIBUTION_GROUPS"]
    if (firebaseDistGroups.isNullOrBlank()) {
        firebaseDistGroups = "testers"
    }

    android {
        buildTypes {
            debug {
                firebaseAppDistribution {
                    serviceCredentialsFile = firebasePublisher.absolutePath
                    // Same "What's new" text as the Play release (English).
                    releaseNotesFile = file("src/main/play/release-notes/en-US/default.txt").absolutePath
                    groups = firebaseDistGroups
                }
            }
            release {
                firebaseAppDistribution {
                    serviceCredentialsFile = firebasePublisher.absolutePath
                    // Same "What's new" text as the Play release (English).
                    releaseNotesFile = file("src/main/play/release-notes/en-US/default.txt").absolutePath
                    groups = firebaseDistGroups
                }
            }
        }
    }

    /**
     * Our APK path leads to our universal APK file - to guarantee that it's present, make each
     * distribution upload task depend on the matching assemble task.
     * (AGP 9 removed applicationVariants, so the upload tasks are matched by name instead.)
     */
    tasks.matching { it.name.startsWith("appDistributionUpload") }.configureEach {
        val variantName = name.removePrefix("appDistributionUpload")
        if (variantName.isNotEmpty()) {
            dependsOn("assemble$variantName")
        }
    }
} else {
    println("----- Firebase Distribution Publisher not available -----")
}

android {

    namespace = "com.naveenapps.expensemanager"

    defaultConfig {
        applicationId = "com.naveenapps.expensemanager"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            enableUnitTestCoverage = true
        }
        create("macrobenchmark") {
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
        release {
            isShrinkResources = true
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            val keyStore = runCatching { signingConfigs.getByName("release") }.getOrNull()
                ?: signingConfigs.getByName("debug")

            signingConfig = keyStore
        }
    }

    lint {
        baseline = file("lint-baseline.xml")
    }

    testOptions {
        managedDevices {
            // AGP 9: managed emulators live in `localDevices` (typed to ManagedVirtualDevice);
            // the generic `devices` container from AGP 8 no longer works with the new DSL.
            localDevices {
                maybeCreate("pixel2api30").apply {
                    // Use device profiles you typically see in Android Studio.
                    device = "Pixel 2"
                    // Use only API levels 27 and higher.
                    apiLevel = 30
                    // To include Google services, use "google".
                    systemImageSource = "aosp"
                }
            }
        }
        // One JVM per test class: Context.preferencesDataStore delegates are process-wide, so the
        // first Robolectric test to resolve the stores would pin them to its own files folder and
        // StoreFilesTest would look in the wrong place (OpenSpec change wire-koin-for-ios).
        unitTests.all { it.forkEvery = 1L }
    }
}

dependencies {
    // Design system lint checks (see CLAUDE.md "Design system").
    lintChecks(project(":lint-rules"))

    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:database"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:datastore"))
    implementation(project(":core:navigation"))
    // Both came through com.naveenapps:designsystem until 1.4.36.
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.runtime.tracing)
    implementation(project(":core:notification"))
    implementation(project(":core:repository"))
    implementation(project(":core:settings"))

    implementation(project(":feature:account"))
    implementation(project(":feature:analysis"))
    implementation(project(":feature:budget"))
    implementation(project(":feature:debt"))
    implementation(project(":feature:tag"))
    implementation(project(":feature:category"))
    implementation(project(":feature:dashboard"))
    // The shared app shell: App(), the NavHost and Home (OpenSpec change add-shared-app-shell).
    implementation(project(":appshell"))
    implementation(project(":feature:transaction"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:filter"))
    implementation(project(":feature:country"))
    implementation(project(":feature:currency"))

    implementation(project(":feature:settings"))
    implementation(project(":feature:theme"))
    implementation(project(":feature:language"))
    implementation(project(":feature:export"))
    implementation(project(":feature:reminder"))
    implementation(project(":feature:currency"))
    implementation(project(":feature:about"))

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    implementation(libs.androidx.splash.screen)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.material)
    implementation(libs.androidx.profileinstaller)

    implementation(libs.kotlinx.coroutines.android)


    implementation(libs.app.update.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    // Debug-only demo data (app/src/debug) wipes the database with RoomDatabase.clearAllTables(),
    // which needs Room on this module's classpath (core:database keeps it as an implementation detail).
    debugImplementation(libs.room3.runtime)
    // Debug-only Google Drive backup spike (app/src/debug/.../drive): the Google authorization dialog.
    debugImplementation(libs.google.play.services.auth)
    // Android Studio's preview renderer (came through core:designsystem's debugApi before it became multiplatform).
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(project(":core:testing"))
    // StoreFilesTest / AndroidKoinGraphTest (OpenSpec change wire-koin-for-ios): the app's real
    // Koin modules under Robolectric, writing through the DataStore files.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.dataStore.preference)
    // AndroidKoinGraphTest replaces the Firebase singletons with mocks (no FirebaseApp in unit tests).
    testImplementation(libs.firebase.config)
    androidTestImplementation(project(":core:testing"))
}

fun String.toCapital(): String {
    return this.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(
            Locale.getDefault()
        ) else it.toString()
    }
}

// The home-screen widget (Glance) needs Android drawable IDs for category icons, which Compose
// resources don't give. Copy core:designsystem's icons into a generated res folder so the widget
// draws the same files (OpenSpec change make-designsystem-resources-multiplatform, design D6).
// One name collides on purpose: core:notification's account_balance_wallet is the same file.
abstract class GenerateWidgetIcons : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val icons: DirectoryProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun copy() {
        val out = output.get().asFile
        out.deleteRecursively()
        val drawable = File(out, "drawable").apply { mkdirs() }
        icons.get().asFile.listFiles { file -> file.extension == "xml" }.orEmpty().forEach { icon ->
            icon.copyTo(File(drawable, icon.name))
        }
    }
}

val generateWidgetIcons = tasks.register<GenerateWidgetIcons>("generateWidgetIcons") {
    icons.set(rootProject.layout.projectDirectory.dir("core/designsystem/src/commonMain/composeResources/drawable"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(generateWidgetIcons, GenerateWidgetIcons::output)
    }
}
