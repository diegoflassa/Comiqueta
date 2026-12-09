package dev.diegoflassa.comiqueta.core.data.archive

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * Pins the page filter and the reading order the owner made canonical on 2026-12-09 (PLAN_45 Q1): the viewer's.
 * The library scan used its own - case-sensitive, without `.bmp` - so its cover could differ from page 1.
 */
class ComicPageOrderTest {

    @Test
    fun `every image format the viewer showed is a page, in any case`() {
        listOf("p.jpg", "p.JPEG", "p.png", "p.Gif", "p.webp", "p.BMP", "dir/p.jpg").forEach {
            assertWithMessage(it).that(ComicPageOrder.isPage(it)).isTrue()
        }
    }

    @Test
    fun `what is not an image is not a page`() {
        listOf("ComicInfo.xml", "notes.txt", "jpg", "page", "p.jpg.txt", "", null).forEach {
            assertWithMessage(it.toString()).that(ComicPageOrder.isPage(it)).isFalse()
        }
    }

    @Test
    fun `names compare ignoring case, so the scanner's old cover pick no longer sorts first`() {
        assertThat(ComicPageOrder.sorted(listOf("Cover.jpg", "a01.jpg"))).containsExactly("a01.jpg", "Cover.jpg").inOrder()
    }

    @Test
    fun `digit runs compare by value`() {
        assertThat(ComicPageOrder.sorted(listOf("page10.jpg", "page2.jpg", "page1.jpg")))
            .containsExactly("page1.jpg", "page2.jpg", "page10.jpg").inOrder()
    }

    @Test
    fun `a digit run sorts before letters`() {
        assertThat(ComicPageOrder.sorted(listOf("b.jpg", "000.bmp", "a1.jpg")))
            .containsExactly("000.bmp", "a1.jpg", "b.jpg").inOrder()
    }

    @Test
    fun `a name compares run by run, and the one that runs out first sorts first`() {
        // "a.jpg" is one text run, and "a" is a prefix of it, so "a1.jpg" sorts first - as the viewer always did.
        assertThat(ComicPageOrder.sorted(listOf("a.jpg", "a1.jpg"))).containsExactly("a1.jpg", "a.jpg").inOrder()
        assertThat(ComicPageOrder.naturalOrder.compare("cap1", "cap1b")).isLessThan(0)
        assertThat(ComicPageOrder.naturalOrder.compare("cap1b", "cap1")).isGreaterThan(0)
    }

    @Test
    fun `names equal under the order keep their order in the archive`() {
        assertThat(ComicPageOrder.sorted(listOf("p01.jpg", "P1.jpg", "p1.jpg")))
            .containsExactly("p01.jpg", "P1.jpg", "p1.jpg").inOrder()
        assertThat(ComicPageOrder.naturalOrder.compare("p01.jpg", "p1.jpg")).isEqualTo(0)
    }

    @Test
    fun `a digit run longer than a Long compares by value instead of throwing`() {
        val huge = "p123456789012345678901234567890.jpg"
        val bigger = "p923456789012345678901234567890.jpg"

        assertThat(ComicPageOrder.sorted(listOf(bigger, huge, "p9.jpg"))).containsExactly("p9.jpg", huge, bigger).inOrder()
    }
}
