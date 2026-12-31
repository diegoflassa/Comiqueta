import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import io.gitlab.arturbosch.detekt.Detekt
import java.util.Properties

val firebaseAppDistributionProps = Properties()
// Try to read from project root first, then from app module directory as a fallback for CI
var firebasePropsFile = project.rootProject.file("firebase_app_distribution.properties")
if (!firebasePropsFile.exists() || !firebasePropsFile.isFile) {
    firebasePropsFile = project.file("firebase_app_distribution.properties")
}

if (firebasePropsFile.exists() && firebasePropsFile.isFile) {
    firebasePropsFile.inputStream().use {
        firebaseAppDistributionProps.load(it)
    }
}

plugins {
    id("android-application-convention")
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.perf)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.hilt.android.gradle.plugin)
    alias(libs.plugins.firebase.appdistribution.gradle)
    alias(libs.plugins.arturbosch.detekt)
}

// Configure Firebase App Distribution
firebaseAppDistributionDefault {
    // Attempt to load appId and testers from properties file if it exists (for local convenience)
    if (firebasePropsFile.exists()) {
        appId = firebaseAppDistributionProps.getProperty("firebase.appdistribution.appId") ?: ""
        val configuredTesters =
            firebaseAppDistributionProps.getProperty("firebase.appdistribution.testers") ?: ""
        if (configuredTesters.isNotEmpty()) {
            testers = configuredTesters
        }
    }

    val googleAppCredentials = System.getenv("GOOGLE_APPLICATION_CREDENTIALS")
    val ciProjectPropertyCredentialsFile =
        project.providers.gradleProperty("comiqueta.ci.serviceCredentialsFile").orNull

    if (googleAppCredentials != null && googleAppCredentials.isNotBlank()) {
        serviceCredentialsFile = googleAppCredentials
    } else if (!ciProjectPropertyCredentialsFile.isNullOrBlank()) {
        serviceCredentialsFile = ciProjectPropertyCredentialsFile
    }

    releaseNotes = "Debug test version from Gradle."
}

// The mapping file makes the crash reports of a published build readable. An unsigned build cannot be published, so it
// sends nothing to Firebase.
android.buildTypes.named("release") {
    configure<CrashlyticsExtension> {
        mappingFileUploadEnabled = signingConfig != null
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(JavaVersion.VERSION_21.toString().toInt()))
    }
}

detekt {
    buildUponDefaultConfig = true
    allRules = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    // baseline = file("$projectDir/config/baseline.xml")
}

tasks.withType<Detekt>().configureEach {
    reports {
        html.required.set(true)
        // checkstyle.required.set(true)
        sarif.required.set(true)
        md.required.set(true)
    }
}

dependencies {
    // Modules
    implementation(project(":core"))
    implementation(project(":feature-home"))
    implementation(project(":feature-settings"))
    implementation(project(":feature-categories"))
    implementation(project(":feature-viewer"))
    implementation(project(":feature-ads"))

    // Parent of the app's themes
    implementation(libs.com.google.android.material)

    // Common Testing
    testImplementation(libs.junit)
    testImplementation(libs.com.google.truth)
    testImplementation(libs.org.robolectric)
    // Start-up calls the Clarity, Firebase and WorkManager entry points statically: MyApplicationTest stubs them.
    testImplementation(libs.org.mockito.kotlin)
    // Reads which tree start-up planted; :core does not expose Timber
    testImplementation(libs.com.jakewharton.timber)
    testImplementation(platform(libs.ax.compose.bom))
    testImplementation(libs.ax.compose.ui.test.junit4)
    // MainActivity's own wiring runs in Hilt's graph, with the ad consent replaced: MainActivityAdConsentTest
    testImplementation(libs.com.google.dagger.hilt.android.testing)
    testImplementation(libs.ax.work.testing)
    kspTest(libs.kotlin.metadata.jvm)
    kspTest(libs.com.google.dagger.hilt.android.compiler)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.ax.test.ext.junit)
    androidTestImplementation(libs.ax.test.runner)

    // Compose
    implementation(platform(libs.ax.compose.bom))
    implementation(libs.ax.compose.ui)
    implementation(libs.ax.compose.material3)
    implementation(libs.ax.activity.compose)

    // Compose Testing
    debugImplementation(libs.ax.compose.ui.test.manifest)

    // Compose Navigation 3
    implementation(libs.ax.navigation3.runtime)
    implementation(libs.ax.navigation3.ui)
    // Settings and Categories side by side in a wide window
    implementation(libs.ax.compose.material3.adaptive.navigation3)

    // Firebase - analytics and performance collect on their own, with no call from the code
    implementation(platform(libs.com.google.firebase.bom))
    implementation(libs.com.google.firebase.crashlytics)
    implementation(libs.com.google.firebase.analytics)
    implementation(libs.com.google.firebase.perf)

    // Dagger & Hilt
    implementation(libs.com.google.dagger.hilt.android)
    // Hilt reads Kotlin metadata with this library, and the copy it ships with is older than our Kotlin.
    ksp(libs.kotlin.metadata.jvm)
    ksp(libs.com.google.dagger.hilt.android.compiler)
    implementation(libs.ax.hilt.work)

    // Lifecycle
    implementation(libs.ax.lifecycle.common)
    implementation(libs.ax.lifecycle.runtime.compose)

    // Worker
    implementation(libs.ax.work.runtime)

    // Coil - the app decides how much memory the covers may take
    implementation(libs.io.coil.kt.coil3.coil.compose)

    // Splashscreen - the parent of the starting theme
    implementation(libs.ax.core.splashscreen)

    // Startup - the manifest declares its InitializationProvider
    implementation(libs.ax.startup.runtime)

    // Other
    implementation(libs.com.microsoft.clarity.compose)

    // OkHttp reaches the app through Firebase Performance, which asks for 4.x. A constraint adds no dependency; it
    // holds the version the app has been shipping.
    constraints {
        implementation(libs.com.squareup.okhttp3)
    }
}

// Lint reads the code Hilt generates for the unit tests, but AGP does not order the two: run together, lint could
// find a file KSP had just deleted.
tasks.matching { it.name == "lintAnalyzeDebugUnitTest" }.configureEach {
    mustRunAfter("kspDebugUnitTestKotlin")
}

configurations.all {
    exclude(group = "com.google.auto.value", module = "auto-value")
}
