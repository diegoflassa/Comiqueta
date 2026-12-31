package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The colour of the sheet behind a page or a spread. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PageEdgeColorTest {

    private val matched = ViewerUIState(
        pageCount = 3,
        readingMode = ReadingMode.DOUBLE,
        isEdgeMatchingEnabled = true,
        pageEdgeColors = mapOf(0 to Color.White, 1 to Color.Black, 2 to Color.Red)
    )

    @Test
    fun `a spread takes half of each of its pages`() {
        val sheet = matched.sheetColor(listOf(0, 1))

        assertThat(sheet.red).isWithin(TOLERANCE).of(0.5f)
        assertThat(sheet.green).isEqualTo(sheet.red)
        assertThat(sheet.blue).isEqualTo(sheet.red)
    }

    @Test
    fun `the page left over at the end takes its own`() {
        assertThat(matched.sheetColor(listOf(2))).isEqualTo(Color.Red)
    }

    @Test
    fun `a spread is black while either page has no colour`() {
        val oneKnown = matched.copy(pageEdgeColors = mapOf(0 to Color.White))

        assertThat(oneKnown.sheetColor(listOf(0, 1))).isEqualTo(Color.Black)
    }

    @Test
    fun `a webtoon stays black`() {
        assertThat(matched.copy(readingMode = ReadingMode.WEBTOON).sheetColor(listOf(2))).isEqualTo(Color.Black)
    }

    private companion object {
        const val TOLERANCE = 0.01f
    }
}
