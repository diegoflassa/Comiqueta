package dev.diegoflassa.buildLogic

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.*

object Configuracoes {
    const val APP_PREFIX = "cmqt"
    const val DIEGOFLASSA_ID = "dev.diegoflassa"
    const val APPLICATION_ID = "$DIEGOFLASSA_ID.comiqueta"
    const val MINIMUM_SDK = 29
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 1
    const val TARGET_SDK = 37
    const val BUILD_TOOLS_VERSION = "36.1.0"

    /** What a release calls itself, to the user and in Google Play. Raised by hand for each release. */
    const val VERSION_NAME = "1.0.0"

    private var buildCountValue: Int = 0
    private var initialized = false

    /**
     * Increment the build count by reading from version.properties, incrementing the count,
     * and writing it back. This method MUST be called from a Gradle build script
     * (e.g., app/build.gradle.kts or root build.gradle.kts) during its configuration phase.
     *
     * @param actualRootProjectDir The root directory of the main project (e.g., project.rootDir).
     */
    fun incrementBuildCount(actualRootProjectDir: File, isAssembleTask: Boolean = false) {
        println("Configurations: initializeBuildCount CALLED with rootDir: ${actualRootProjectDir.absolutePath}")
        val versionPropsFile = File(actualRootProjectDir, "version.properties")
        val versionProps = Properties()
        println("Configurations: Using version.properties file: ${versionPropsFile.absolutePath}")

        val currentCodeFromFile: Int
        if (versionPropsFile.exists()) {
            FileInputStream(versionPropsFile).use { fis -> versionProps.load(fis) }
            currentCodeFromFile = (versionProps["VERSION_CODE"] ?: "0").toString().toInt()
            println("Configurations: Read from ${versionPropsFile.name}: $currentCodeFromFile")
        } else {
            versionProps["VERSION_CODE"] = "0"
            currentCodeFromFile = 0
            println("Configurations: ${versionPropsFile.name} not found. Initial count from file: 0.")
        }
        if (isAssembleTask) {
            println("Configurations: Assembly task. Incrementing build count from $currentCodeFromFile to ${currentCodeFromFile + 1}.")
            buildCountValue = currentCodeFromFile + 1
            versionProps["VERSION_CODE"] = buildCountValue.toString()

            FileOutputStream(versionPropsFile).use { fos ->
                versionProps.store(fos, "Build version counter")
            }
            println("Configurations: New VERSION_CODE written to ${versionPropsFile.name}: $buildCountValue")
        } else {
            println("Configurations: Not an assembly task. Skipping.")
        }
        initialized = true
    }

    val VERSION_CODE: Int
        get() {
            if (!initialized) {
                println("Configurations: WARNING: VERSION_CODE accessed before initializeBuildCount was called! Returning a default.")
            }
            return (2 * 1000) + buildCountValue
        }

    /** Tells one build from the next: a debug build adds it to its version, and every file name carries it. */
    val BUILD_SUFFIX: String
        get() {
            if (!initialized) {
                println("Configurations: WARNING: BUILD_SUFFIX accessed before initializeBuildCount was called! Returning a default.")
            }
            return "-build_$buildCountValue"
        }
}
