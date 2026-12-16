import io.gitlab.arturbosch.detekt.Detekt

// :app's detekt run for every library module, by the same config/detekt/detekt.yml. What a module already had when
// this arrived is listed in its baseline, so only new code is held to the rules; a baselined file is cleared by the
// next task that touches it.
plugins {
    id("io.gitlab.arturbosch.detekt")
}

detekt {
    buildUponDefaultConfig = true
    allRules = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    baseline = file("$rootDir/config/detekt/baseline-${project.name}.xml")
}

tasks.withType<Detekt>().configureEach {
    reports {
        html.required.set(true)
        sarif.required.set(true)
        md.required.set(true)
    }
}
