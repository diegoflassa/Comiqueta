plugins {
    id("android-library-convention")
    id("com.android.library")
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "dev.diegoflassa.comiqueta.home"
}

dependencies {
    // Módulos
    implementation(project(":core"))
    implementation(project(":feature-ads"))

    // Common Testing
    testImplementation(libs.junit)
    testImplementation(libs.ax.test.core)
    testImplementation(libs.org.jetbrains.kotlinx.coroutines.test)
    testImplementation(libs.org.mockito.core)
    testImplementation(libs.org.mockito.kotlin)
    testImplementation(libs.com.google.truth)
    testImplementation(libs.app.cash.turbine)
    // Captures what a class logs; :core does not expose Timber
    testImplementation(libs.com.jakewharton.timber)
    // Stands in for the banner's AdView; :feature-ads keeps the ads SDK to itself
    testImplementation(libs.play.services.ads.api)
    // The widget and screen suites render Compose on Robolectric
    testImplementation(libs.org.robolectric)
    testImplementation(platform(libs.ax.compose.bom))
    testImplementation(libs.ax.compose.ui.test.junit4)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.ax.test.ext.junit)
    androidTestImplementation(libs.ax.test.runner)
    androidTestImplementation(platform(libs.ax.compose.bom))
    androidTestImplementation(libs.ax.compose.ui.test)
    androidTestImplementation(libs.ax.compose.ui.test.junit4)
    debugImplementation(libs.ax.compose.ui.test.manifest)

    // Compose
    implementation(platform(libs.ax.compose.bom))
    implementation(libs.ax.compose.ui)
    implementation(libs.ax.compose.ui.graphics)
    implementation(libs.ax.compose.ui.tooling.preview)
    implementation(libs.ax.compose.material3)
    implementation(libs.ax.compose.material.icons.core)
    implementation(libs.ax.compose.material.icons.extended)
    implementation(libs.ax.activity.compose)
    implementation(libs.ax.lifecycle.runtime.compose)
    debugImplementation(libs.ax.compose.ui.tooling)

    // AndroidX and other libraries
    implementation(libs.ax.core)
    implementation(libs.ax.lifecycle.viewmodel)
    implementation(libs.ax.paging.common)
    implementation(libs.ax.paging.compose)
    implementation(libs.io.coil.kt.coil3.coil.compose)

    // Firebase
    implementation(platform(libs.com.google.firebase.bom))
    implementation(libs.com.google.firebase.crashlytics)

    // Dagger & Hilt
    implementation(libs.com.google.dagger.hilt.android)
    ksp(libs.com.google.dagger.hilt.android.compiler)
    implementation(libs.ax.hilt.lifecycle.viewmodel.compose)
}
