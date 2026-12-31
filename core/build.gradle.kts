plugins {
    id("android-library-convention")
    id("com.android.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.hilt.android.gradle.plugin)
    alias(libs.plugins.androidx.room)
}

android {
    namespace = "dev.diegoflassa.comiqueta.core"
}

kotlin {
    jvmToolchain(JavaVersion.VERSION_21.toString().toInt())
}

room {
    schemaDirectory("$projectDir/../schemas")
}

dependencies {
    // Common
    implementation(libs.ax.core)
    implementation(libs.ui.text.google.fonts)

    // Common Testing
    testImplementation(libs.junit)
    testImplementation(libs.ax.test.core)
    testImplementation(libs.org.jetbrains.kotlinx.coroutines.test)
    testImplementation(libs.org.mockito.core)
    testImplementation(libs.org.mockito.kotlin)
    testImplementation(libs.app.cash.turbine)
    testImplementation(libs.com.google.truth)
    // The DAO suites run Room on Robolectric's SQLite
    testImplementation(libs.org.robolectric)
    // The scan worker suite runs SafFolderScanWorker.doWork() with TestListenableWorkerBuilder
    testImplementation(libs.ax.work.testing)

    // AndroidTest specific common dependencies
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.ax.test.core)
    androidTestImplementation(libs.ax.test.ext.junit)
    androidTestImplementation(libs.ax.test.runner)
    androidTestImplementation(libs.org.jetbrains.kotlinx.coroutines.test)

    // Compose
    implementation(platform(libs.ax.compose.bom))
    implementation(libs.ax.compose.ui)
    implementation(libs.ax.compose.ui.graphics)
    implementation(libs.ax.compose.material3)
    implementation(libs.ax.compose.ui.tooling.preview)
    debugImplementation(libs.ax.compose.ui.tooling)
    testImplementation(platform(libs.ax.compose.bom))
    testImplementation(libs.ax.compose.ui.test.junit4)
    debugImplementation(libs.ax.compose.ui.test.manifest)

    // AndroidX and other libraries
    implementation(libs.ax.activity)
    implementation(libs.ax.lifecycle.viewmodel)
    implementation(libs.ax.lifecycle.runtime.compose)

    // Folds and hinges, read by WindowLayout
    implementation(libs.ax.window)
    testImplementation(libs.ax.window.testing)
    implementation(libs.ax.paging.common)
    implementation(libs.kotlinx.serialization.core)

    // Compose Navigation 3 - exported, because the public Screen type is a NavKey
    api(libs.ax.navigation3.runtime)

    // Firebase
    implementation(platform(libs.com.google.firebase.bom))
    implementation(libs.com.google.firebase.crashlytics)

    // Timber
    implementation(libs.com.jakewharton.timber)

    // Room
    implementation(libs.ax.room.runtime)
    ksp(libs.ax.room.compiler)
    implementation(libs.ax.room.paging)
    // Work testing
    androidTestImplementation(libs.ax.work.testing)

    // Dagger & Hilt
    implementation(libs.com.google.dagger.hilt.android)
    ksp(libs.com.google.dagger.hilt.android.compiler)
    implementation(libs.ax.hilt.common)
    ksp(libs.ax.hilt.compiler)
    implementation(libs.ax.hilt.lifecycle.viewmodel.compose)
    implementation(libs.ax.hilt.work)

    // Worker
    implementation(libs.ax.work.runtime)

    // Documentfile
    implementation(libs.ax.documentfile)

    // DataStore
    implementation(libs.ax.datastore.preferences)

    // Apache Commons Compress
    implementation(libs.org.apache.commons.compress)

    // Rar File
    implementation(libs.org.github.junrar)

    // 7z's LZMA and LZMA2 coders, which commons-compress loads only when this is present
    implementation(libs.org.tukaani.xz)
    // ComicInfo.xml is parsed through XmlPullParser, which android.jar only stubs on the JVM
    testImplementation(libs.net.sf.kxml.kxml2)
}
