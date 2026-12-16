plugins {
    `kotlin-dsl`
}
dependencies {
    implementation(libs.android.gradle.plugin.library)
    implementation(libs.kotlin.gradle.plugin.library)
    implementation(libs.ksp.gradle.plugin.library)
    implementation(libs.ktlint.gradle.plugin.library)
    implementation(libs.detekt.gradle.plugin.library)
}
