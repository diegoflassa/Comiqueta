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
// rule instance holds one import list, and the boundaries forbid different imports. `./gradlew detekt` runs all three.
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

val detektFeatureUiBoundary = tasks.register<Detekt>("detektFeatureUiBoundary") {
    group = "verification"
    description = "Fails when a feature's ui/ package imports core/data, other than its logger and build-time Config."
    setSource(files(subprojects.filter { it.name.startsWith("feature-") }.map { it.file("src/main") }))
    include("**/ui/**/*.kt")
    config.setFrom(files("config/detekt/boundary-feature-ui.yml"))
    buildUponDefaultConfig = false
    reports {
        txt.required.set(true)
        txt.outputLocation.set(layout.buildDirectory.file("reports/detekt/featureUiBoundary.txt"))
        html.required.set(false)
        xml.required.set(false)
        sarif.required.set(false)
        md.required.set(false)
    }
}

// The module graph ARCHITECTURE.md states: a feature depends on :core and, by the one exception, on :feature-ads, which
// depends on no feature. The import guards above cannot see a dependency that is declared and not yet imported from.
// Configure-on-demand would leave the features unread when only root tasks are asked for, and the check would pass
val featureProjects = subprojects.filter { it.name.startsWith("feature-") }
featureProjects.forEach { evaluationDependsOn(it.path) }

val checkModuleGraph = tasks.register("checkModuleGraph") {
    group = "verification"
    description = "Fails when a feature module depends on a feature other than :feature-ads, or :feature-ads on any."
    val forbidden = featureProjects.flatMap { feature ->
        feature.configurations
            .flatMap { it.dependencies.withType(ProjectDependency::class.java) }
            .map { it.path }
            // AGP makes a module depend on itself for its own instrumented tests
            .filter { it != feature.path && it.startsWith(":feature-") && it != ":feature-ads" }
            .map { "${feature.path} -> $it" }
    }.distinct()
    inputs.property("forbiddenModuleDependencies", forbidden)
    doLast {
        if (forbidden.isNotEmpty()) {
            throw GradleException("Forbidden module dependencies (ARCHITECTURE.md, Dependency Rule): ${forbidden.joinToString()}")
        }
    }
}

tasks.named("detekt") {
    dependsOn(detektDomainBoundary, detektFeatureBoundary, detektFeatureUiBoundary, checkModuleGraph)
}
