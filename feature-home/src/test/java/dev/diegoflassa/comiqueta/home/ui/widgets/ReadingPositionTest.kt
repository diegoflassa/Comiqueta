package dev.diegoflassa.comiqueta.home.ui.widgets

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import org.junit.Test

/**
 * The reading position a Home item shows (KI-08): the page number the reader sees - the saved 0-based index plus
 * one - out of the counted pages, and the progress bar only for a comic started and not finished.
 */
class ReadingPositionTest {

    @Test
    fun `the saved page index is shown as its page number`() {
        val position = Comic(lastPageRead = 10, pageCount = 22).readingPosition()

        assertThat(position).isEqualTo(ReadingPosition(pageNumber = 11, pageCount = 22))
    }

    @Test
    fun `a comic never opened is on its first page`() {
        assertThat(Comic(lastPageRead = 0, pageCount = 22).readingPosition())
            .isEqualTo(ReadingPosition(pageNumber = 1, pageCount = 22))
    }

    @Test
    fun `a finished comic is on its last page`() {
        assertThat(Comic(lastPageRead = 21, pageCount = 22, hasBeenRead = true).readingPosition())
            .isEqualTo(ReadingPosition(pageNumber = 22, pageCount = 22))
    }

    @Test
    fun `a comic whose pages are not counted has a page number and no total`() {
        val position = Comic(lastPageRead = 10, pageCount = 0).readingPosition()

        assertThat(position).isEqualTo(ReadingPosition(pageNumber = 11, pageCount = null))
        assertThat(position.fraction).isNull()
    }

    @Test
    fun `a saved page past a shorter file is shown as its last page`() {
        assertThat(Comic(lastPageRead = 29, pageCount = 22).readingPosition())
            .isEqualTo(ReadingPosition(pageNumber = 22, pageCount = 22))
    }

    @Test
    fun `a negative saved index is shown as the first page`() {
        assertThat(Comic(lastPageRead = -3, pageCount = 22).readingPosition().pageNumber).isEqualTo(1)
    }

    @Test
    fun `the progress is the share of the pages reached`() {
        assertThat(Comic(lastPageRead = 10, pageCount = 22).readingPosition().fraction).isEqualTo(0.5f)
    }

    @Test
    fun `only a comic started and not finished is in progress`() {
        assertThat(Comic(lastPageRead = 10, pageCount = 22).isReadingInProgress()).isTrue()
        assertThat(Comic(lastPageRead = 0, pageCount = 22).isReadingInProgress()).isFalse()
        assertThat(Comic(lastPageRead = 21, pageCount = 22, hasBeenRead = true).isReadingInProgress()).isFalse()
        assertThat(Comic(lastPageRead = 10, pageCount = 0).isReadingInProgress()).isFalse()
    }
}
