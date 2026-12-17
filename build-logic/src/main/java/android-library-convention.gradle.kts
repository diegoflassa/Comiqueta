import com.android.build.api.dsl.LibraryExtension
import dev.diegoflassa.buildLogic.Configuracoes

// Apply common plugins for an Android library
plugins {
    //alias(libs.plugins.android.library)
    id("com.android.library")
    //alias(libs.plugins.kotlin.parcelize)
    // id("org.jetbrains.kotlin.parcelize")
    //alias(libs.plugins.com.google.devtools.ksp)
    id("com.google.devtools.ksp")
    id("ktlint-convention")
    id("detekt-convention")
    id("connected-test-guard-convention")
}

// Access the Android Library extension using the new API interface
configure<LibraryExtension> {
    compileSdk {
        version = release(Configuracoes.COMPILE_SDK) {
            minorApiLevel = Configuracoes.COMPILE_SDK_MINOR
        }
    }
    // buildToolsVersion might not be available in LibraryExtension interface or deprecated?
    // In AGP 8+, buildToolsVersion is often optional/determined by plugin.
    // If needed: (this as? com.android.build.gradle.LibraryExtension)?.buildToolsVersion = ...
    // But mostly we can skip it or set it if the DSL allows.
    // buildToolsVersion = Configuracoes.BUILD_TOOLS_VERSION

    defaultConfig {
        minSdk = Configuracoes.MINIMUM_SDK

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
        getByName("debug") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    testOptions {
        unitTests {
            // The ViewModel suites construct real UI states, and those defaults read Android
            // constants (Uri.EMPTY, android.util.Log levels). Against the stub android.jar every
            // such member throws "not mocked", so without this the suites cannot run on the JVM
            // at all. Returning defaults keeps them host-side instead of forcing Robolectric.
            isReturnDefaultValues = true
            // Robolectric reads the merged resources of the module under test; without this the
            // suites that run under it cannot resolve R.string lookups made on error paths.
            isIncludeAndroidResources = true
            all { test ->
                // Robolectric's API 36 runtime writes FileDescriptor internals through
                // jdk.internal.access, which JDK 17+ does not export: without this every suite that
                // runs under it fails in its setup, before a single assertion.
                test.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
            }
        }
    }
}
