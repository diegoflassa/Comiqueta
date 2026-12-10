import io.gitlab.arturbosch.detekt.Detekt

apply(from = "./config/keystore.gradle.kts")

@Suppress("UNCHECKED_CAST")
val verifyKeystore = extra["verifyKeystore"] as () -> Unit

plugins {
    alias(libs.plugins.com.osacky.doctor)
    alias(libs.plugins.org.jetbrains.kotlinx.kover)
    alias(libs.plugins.jlleitschuh.ktlint) apply false
    // Applied here for the layer-boundary guards below; :app applies it again for its own full run.
    alias(libs.plugins.arturbosch.detekt)
    alias(libs.plugins.com.android.application) apply false
    alias(libs.plugins.com.android.library) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.com.google.devtools.ksp) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.firebase.perf) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.hilt.android.gradle.plugin) apply false
    alias(libs.plugins.firebase.appdistribution.gradle) apply false
    alias(libs.plugins.androidx.room) apply false
}

verifyKeystore()

// The layer boundaries conductor/rules/ARCHITECTURE.md states, enforced so a leak fails the build instead of waiting
// for an audit. Each guard is one detekt run of one rule, ForbiddenImport, over the tree that boundary governs: one
// rule instance holds one import list, and the two boundaries forbid different imports. `./gradlew detekt` runs both.
val detektDomainBoundary by tasks.registering(Detekt::class) {
    group = "verification"
    description = "Fails when a domain package - core/domain or a feature's domain/ - imports Android, androidx " +
        "(except PagingData) or core/data."
    setSource(files("core/src/main", subprojects.filter { it.name.startsWith("feature-") }.map { it.file("src/main") }))
    include("**/domain/**/*.kt")
    config.setFrom(files("config/detekt/boundary-domain.yml"))
    buildUponDefaultConfig = false
    reports {
        txt.required.set(true)
        txt.outputLocation.set(layout.buildDirectory.file("reports/detekt/domainBoundary.txt"))
        html.required.set(false)
        xml.required.set(false)
        sarif.required.set(false)
        md.required.set(false)
    }
}

val detektFeatureBoundary by tasks.registering(Detekt::class) {
    group = "verification"
    description = "Fails when a feature module imports the Room database or the scan worker of core/data, WorkManager or DataStore."
    setSource(files(subprojects.filter { it.name.startsWith("feature-") }.map { it.file("src/main") }))
    include("**/*.kt")
    config.setFrom(files("config/detekt/boundary-features.yml"))
    buildUponDefaultConfig = false
    reports {
        txt.required.set(true)
        txt.outputLocation.set(layout.buildDirectory.file("reports/detekt/featureBoundary.txt"))
        html.required.set(false)
        xml.required.set(false)
        sarif.required.set(false)
        md.required.set(false)
    }
}

tasks.named("detekt") {
    dependsOn(detektDomainBoundary, detektFeatureBoundary)
}
