package dev.diegoflassa.comiqueta

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.di.USER_PREFERENCES_NAME
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * What Android backs up: the library's database and the user's preferences, by the names the code gives them. A backup
 * over 25 MB is dropped whole, and the covers of a large library pass that alone, so the covers stay out: a rescan makes
 * them again. A renamed file would drop out of the backup in silence, which is what the names here are for.
 */
class BackupRulesTest {

    private val kept = setOf(
        // Room keeps what is not merged yet in the -wal file, or in -journal on a phone short of memory.
        "database" to ComicDatabase.DATABASE_NAME,
        "database" to "${ComicDatabase.DATABASE_NAME}-wal",
        "database" to "${ComicDatabase.DATABASE_NAME}-journal",
        "file" to "datastore/$USER_PREFERENCES_NAME.preferences_pb",
    )

    @Test
    fun `a cloud backup and a device transfer hold the library and the preferences alone`() {
        val rules = parse("data_extraction_rules.xml")

        assertThat(rules.tagName).isEqualTo("data-extraction-rules")
        listOf("cloud-backup", "device-transfer").forEach { section ->
            val sections = rules.getElementsByTagName(section)
            assertWithMessage(section).that(sections.length).isEqualTo(1)
            assertKeepsOnlyTheLibrary(section, sections.item(0) as Element)
        }
    }

    @Test
    fun `Android 11 and older back up the same files`() {
        val rules = parse("backup_rules.xml")

        assertThat(rules.tagName).isEqualTo("full-backup-content")
        assertKeepsOnlyTheLibrary("full-backup-content", rules)
    }

    /** Naming one file to include leaves out every file that is not named, so nothing has to be excluded. */
    private fun assertKeepsOnlyTheLibrary(where: String, section: Element) {
        val includes = section.getElementsByTagName("include")
        val named = (0 until includes.length).map { includes.item(it) as Element }
            .map { it.getAttribute("domain") to it.getAttribute("path") }

        assertWithMessage(where).that(named).containsExactlyElementsIn(kept)
        assertWithMessage(where).that(section.getElementsByTagName("exclude").length).isEqualTo(0)
    }

    private fun parse(name: String): Element =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/xml/$name")).documentElement
}
