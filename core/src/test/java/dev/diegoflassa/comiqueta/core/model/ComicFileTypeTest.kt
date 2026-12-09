package dev.diegoflassa.comiqueta.core.model

import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * Pins which files the library scan indexes, the owner's answer of 2026-12-09 (PLAN_45 Q2): every comic format,
 * CB7 and CBT included, which the scan used to skip although the viewer could open them.
 */
class ComicFileTypeTest {

    @Test
    fun `the library indexes all five comic formats, in any case`() {
        mapOf(
            "a.pdf" to ComicFileType.PDF,
            "b.cbz" to ComicFileType.CBZ,
            "c.CBR" to ComicFileType.CBR,
            "d.cb7" to ComicFileType.CB7,
            "e.Cbt" to ComicFileType.CBT,
            "vol.1.cbz" to ComicFileType.CBZ,
        ).forEach { (name, type) ->
            assertWithMessage(name).that(ComicFileType.forLibrary(name)).isEqualTo(type)
        }
    }

    @Test
    fun `a standalone image or any other file is not a comic for the library`() {
        listOf("cover.jpg", "page.png", "notes.txt", "archive.zip", "cbz", "noextension", "").forEach { name ->
            assertWithMessage(name).that(ComicFileType.forLibrary(name)).isNull()
        }
    }
}
