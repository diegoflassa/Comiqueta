import dev.diegoflassa.buildLogic.Configuracoes
import java.io.FileInputStream
import java.util.Properties
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Get the names of the tasks Gradle was requested to run
val requestedTaskNames = gradle.startParameter.taskNames

// Determine if an assembleDebug or assembleRelease task is among them
val isAssembleTask = requestedTaskNames.any { taskName ->
    taskName.contains("assembleDebug", ignoreCase = true) ||
            taskName.contains("assembleRelease", ignoreCase = true) ||
            taskName.contains("bundleDebug", ignoreCase = true) ||
            taskName.contains("bundleRelease", ignoreCase = true)
}

plugins {
    //alias(libs.plugins.com.android.application)
    id("com.android.application")
    //alias(libs.plugins.com.google.devtools.ksp)
    id("com.google.devtools.ksp")
    id("ktlint-convention")
    id("connected-test-guard-convention")
}

// Call the initialization method from Configuracoes.
Configuracoes.incrementBuildCount(rootProject.rootDir, isAssembleTask)

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
} else {
    println("WARNING: keystore.properties not found. Release builds are not signed.")
}

// Null when the key is not on this machine. The release then builds unsigned, so its shrinking can still be checked.
val releaseKeystoreFile = keystoreProperties.getProperty("KEYSTORE_FILE")
    ?.let(rootProject::file)
    ?.takeIf { it.exists() }

// Configure the main Android Application extension
configure<com.android.build.api.dsl.ApplicationExtension> {
    namespace = Configuracoes.APPLICATION_ID
    compileSdk {
        version = release(Configuracoes.COMPILE_SDK) {
            minorApiLevel = Configuracoes.COMPILE_SDK_MINOR
        }
    }
    buildToolsVersion = Configuracoes.BUILD_TOOLS_VERSION

    println("Setted versionCode to: ${Configuracoes.VERSION_CODE}")
    println("Setted versionName to: ${Configuracoes.VERSION_NAME}")

    defaultConfig {
        applicationId = Configuracoes.APPLICATION_ID
        minSdk = Configuracoes.MINIMUM_SDK
        targetSdk = Configuracoes.TARGET_SDK
        versionCode = Configuracoes.VERSION_CODE
        versionName = Configuracoes.VERSION_NAME
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        register("release") {
            if (releaseKeystoreFile != null) {
                storeFile = releaseKeystoreFile
                storePassword = keystoreProperties.getProperty("KEYSTORE_PASSWORD")
                keyAlias = keystoreProperties.getProperty("KEYSTORE_ALIAS")
                keyPassword = keystoreProperties.getProperty("KEY_PASSWORD")
                enableV3Signing = true
                enableV4Signing = true
            } else {
                println("INFO: The release keystore was not found. Release builds are not signed.")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (releaseKeystoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            versionNameSuffix = Configuracoes.BUILD_SUFFIX
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    testOptions {
        unitTests {
            // Robolectric reads the merged resources of the module under test; without this the
            // suites that run under it cannot resolve R.string lookups.
            isIncludeAndroidResources = true
            all { test ->
                // Robolectric's API 36 runtime writes FileDescriptor internals through
                // jdk.internal.access, which JDK 17+ does not export: without this every suite that
                // runs under it fails in its setup, before a single assertion.
                test.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    lint {
        // The app overrides strings of :core by name, and :core is what reads them. Only an analysis that includes
        // the dependencies can see that they are used.
        checkDependencies = true
    }

    // ksp block is NOT part of ApplicationExtension. It must be top-level.
    // Moving ksp block out of here.
    
    packaging {
        resources {
            excludes += "META-INF/gradle/incremental.annotation.processors"
            excludes += "META-INF/DEPENDENCIES"
            excludes += "META-INF/LICENSE.txt"
            excludes += "META-INF/NOTICE.txt"
            excludes += "META-INF/LGPL2.1"
            excludes += "META-INF/ASL2.0"
        }
    }
}

// KSP configuration must be done via its own extension
configure<com.google.devtools.ksp.gradle.KspExtension> {
    arg("featureFlags", "STRONG_SKIPPING_MODE=ON")
}

// Names the APK and the bundle, e.g. cmqt-app-1.0.0-build_870-debug.apk. A CI run adds the time it ran.
val ciTimeSuffix = if (System.getenv("CI") == "true") {
    "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd_MM_yyyy-HH_mm"))
} else {
    ""
}
configure<BasePluginExtension> {
    archivesName.set("${Configuracoes.APP_PREFIX}-app-${Configuracoes.VERSION_NAME}${Configuracoes.BUILD_SUFFIX}$ciTimeSuffix")
}
