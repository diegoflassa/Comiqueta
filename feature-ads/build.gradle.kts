plugins {
    id("android-library-convention")
    id("com.android.library")
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "dev.diegoflassa.comiqueta.ads"
}

dependencies {
    // Modules
    implementation(project(":core"))

    // Compose
    implementation(platform(libs.ax.compose.bom))
    implementation(libs.ax.compose.ui)
    // Nothing imports it here, but the theme of :core hands out its ColorScheme
    implementation(libs.ax.compose.material3)

    // Ads
    implementation(libs.play.services.ads.api)

    // Testing - the ad composables run on Robolectric with the SDK's loaders mocked
    testImplementation(libs.junit)
    testImplementation(libs.com.google.truth)
    testImplementation(libs.org.mockito.core)
    testImplementation(libs.org.mockito.kotlin)
    testImplementation(libs.org.robolectric)
    testImplementation(platform(libs.ax.compose.bom))
    testImplementation(libs.ax.compose.ui.test.junit4)
    testImplementation(libs.com.jakewharton.timber)
    debugImplementation(libs.ax.compose.ui.test.manifest)
}
