import java.io.File
import org.jlleitschuh.gradle.ktlint.KtlintExtension

// Formatting for every module, not just :app, by the rules in the root .editorconfig - the same rule set Slotify uses.
// Lives here rather than in each build file so the check cannot drift module by module (GRADLE_RULES section 8).
// CI runs ktlintCheck; ktlintFormat fixes what it can.
plugins {
    id("org.jlleitschuh.gradle.ktlint")
}

configure<KtlintExtension> {
    android.set(true)
    ignoreFailures.set(false)
    filter {
        exclude { element ->
            val path = element.file.path
            path.contains("${File.separator}build${File.separator}") ||
                path.contains("${File.separator}generated${File.separator}")
        }
    }
}
