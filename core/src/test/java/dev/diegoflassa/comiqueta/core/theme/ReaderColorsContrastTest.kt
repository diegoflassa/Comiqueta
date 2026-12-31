package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * The reader is drawn on colours of its own, the same in both themes, and what lies under its bars and over a cover is
 * artwork of any colour: the translucent ones are measured over the two extremes, white and black.
 */
class ReaderColorsContrastTest {

    private val barsOver = mapOf(
        "a white page" to ReaderColors.viewerBarSurface.compositeOver(Color.White),
        "a black one" to ReaderColors.viewerBarSurface.compositeOver(Color.Black),
    )

    @Test
    fun `the bars' text reads over a white page and over a black one`() {
        barsOver.forEach { (page, bar) ->
            assertWithMessage("title over $page")
                .that(contrastRatio(ReaderColors.viewerBarText, bar)).isAtLeast(AA_TEXT)
            assertWithMessage("page number over $page")
                .that(contrastRatio(ReaderColors.viewerBarTextSecondary, bar)).isAtLeast(AA_TEXT)
        }
    }

    @Test
    fun `the ring of the page being read is seen over either`() {
        barsOver.forEach { (page, bar) ->
            assertWithMessage(page).that(contrastRatio(ReaderColors.viewerThumbnailRing, bar)).isAtLeast(AA_CONTROL)
        }
    }

    @Test
    fun `what is left of the page slider is seen over either`() {
        barsOver.forEach { (page, bar) ->
            assertWithMessage(page).that(contrastRatio(ReaderColors.viewerSliderRest, bar)).isAtLeast(AA_CONTROL)
        }
    }

    @Test
    fun `what stands in for a missing page reads`() {
        assertThat(contrastRatio(ReaderColors.onViewerPlaceholder, ReaderColors.viewerPlaceholder)).isAtLeast(AA_TEXT)
    }

    @Test
    fun `why a comic did not open reads on the backdrop, and so do the buttons under it`() {
        assertThat(contrastRatio(ReaderColors.viewerErrorOnBlack, ReaderColors.viewerBackdrop)).isAtLeast(AA_TEXT)
        assertThat(contrastRatio(ReaderColors.viewerBarText, ReaderColors.viewerBackdrop)).isAtLeast(AA_TEXT)
    }

    @Test
    fun `what is drawn over a cover reads over a white one`() {
        val ground = ReaderColors.coverScrim.compositeOver(Color.White)

        assertThat(contrastRatio(ReaderColors.onCoverScrim, ground)).isAtLeast(AA_TEXT)
        assertThat(contrastRatio(ReaderColors.coverReadTint, ground)).isAtLeast(AA_TEXT)
    }

    @Test
    fun `the paper is white and the backdrop black`() {
        assertThat(ReaderColors.comicPagePaper).isEqualTo(Color.White)
        assertThat(ReaderColors.viewerBackdrop).isEqualTo(Color.Black)
    }
}
