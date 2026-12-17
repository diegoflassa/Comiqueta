import javax.xml.parsers.DocumentBuilderFactory

// The Android Gradle plugin reports success for a connected test run whose test app crashed before any test ran:
// only the run's XML report records the failure. This reads the reports and fails the build.
val connectedResults = layout.buildDirectory.dir("outputs/androidTest-results/connected")

tasks.matching { it.name.matches(Regex("connected\\w+AndroidTest")) }.configureEach {
    val results = connectedResults
    doLast {
        val parser = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val failed = results.get().asFile.walkTopDown()
            .filter { it.name.startsWith("TEST-") && it.extension == "xml" }
            .filter { report ->
                val suite = parser.parse(report).documentElement
                listOf("failures", "errors").any { (suite.getAttribute(it).toIntOrNull() ?: 0) > 0 }
            }
            .toList()
        if (failed.isNotEmpty()) {
            throw GradleException(
                "The connected test task succeeded, but its reports record a failure:\n" + failed.joinToString("\n")
            )
        }
    }
}
