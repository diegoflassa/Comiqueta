package dev.diegoflassa.comiqueta

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * What R8 may strip from a release. A method declared free of side effects is removed wherever its result is unused, so
 * naming `Log.println` there silences the release's log: `CrashReportingTree` writes to logcat through it, and a
 * redacted release is never a silent one (LOGGING_RULES §8.3). Only the two levels that tree drops may be named.
 */
class ReleaseLogRulesTest {

    private val rules = File("proguard-rules.pro").readLines().map { it.substringBefore('#') }.joinToString("\n")

    private val strippedFromLog = Regex("""-assumenosideeffects\s+class\s+android\.util\.Log\s*\{([^}]*)\}""")
        .findAll(rules)
        .flatMap { block -> Regex("""(\S+)\s*\(""").findAll(block.groupValues[1]) }
        .map { it.groupValues[1] }
        .toSet()

    @Test
    fun `a release strips nothing above debug from the log`() {
        assertThat(strippedFromLog).containsExactly("v", "d")
    }

    @Test
    fun `no rule strips the logging library itself`() {
        assertThat(rules).doesNotContainMatch("""-assumenosideeffects\s+class\s+(timber|dev\.diegoflassa)""")
    }
}
