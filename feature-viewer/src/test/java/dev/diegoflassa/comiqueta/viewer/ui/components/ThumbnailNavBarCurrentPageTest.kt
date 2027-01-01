package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A comic page's own margin is white, like the ring that marks the current thumbnail, and the ring drawn over the art
 * could not be told from it on the phone. The current page's art is held clear of its ring by a dark gap.
 * A page with transparency stands on white paper there, as it does in the reader.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThumbnailNavBarCurrentPageTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a white page does not swallow the current page's ring`() {
        val white = Bitmap.createBitmap(80, 104, Bitmap.Config.ARGB_8888)
            .apply { eraseColor(android.graphics.Color.WHITE) }
            .asImageBitmap()
        composeRule.setContent {
            ComiquetaThemeContent {
                ThumbnailNavBar(
                    uiState = ViewerUIState(pageCount = 2, currentPage = 0, loadedThumbnails = mapOf(0 to white, 1 to white)),
                    onPageSelected = {},
                    onLoadThumbnail = {}
                )
            }
        }

        assertThat(colourInside(page = 1, from = 1.dp)).isEqualTo(ReaderColors.viewerThumbnailRing.toArgb())
        assertThat(colourInside(page = 1, from = 3.dp)).isEqualTo(ReaderColors.viewerPlaceholder.toArgb())
        assertThat(colourInside(page = 2, from = 3.dp)).isEqualTo(Color.White.toArgb())
    }

    @Test
    fun `the clear parts of a page are white paper, not the dark of the cell`() {
        val clear = Bitmap.createBitmap(80, 104, Bitmap.Config.ARGB_8888).asImageBitmap()
        composeRule.setContent {
            ComiquetaThemeContent {
                ThumbnailNavBar(
                    uiState = ViewerUIState(pageCount = 2, currentPage = 0, loadedThumbnails = mapOf(0 to clear, 1 to clear)),
                    onPageSelected = {},
                    onLoadThumbnail = {}
                )
            }
        }

        assertThat(colourInside(page = 2, from = 3.dp)).isEqualTo(ReaderColors.comicPagePaper.toArgb())
    }

    @Test
    fun `both pages of a spread are marked, and both are in view`() {
        composeRule.setContent {
            ComiquetaThemeContent {
                // The right-hand page of the spread of pages 9 and 10
                ThumbnailNavBar(
                    uiState = ViewerUIState(pageCount = 24, currentPage = 9, readingMode = ReadingMode.DOUBLE),
                    onPageSelected = {},
                    onLoadThumbnail = {}
                )
            }
        }

        cellOf(page = 9).assertIsSelected()
        cellOf(page = 10).assertIsSelected()
        cellOf(page = 11).assertIsNotSelected()
        assertThat(cellOf(page = 9).getUnclippedBoundsInRoot().left.value).isAtLeast(0f)
    }

    private fun cellOf(page: Int): SemanticsNodeInteraction {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val description = context.getString(R.string.viewer_components_thumbnail_page_desc, page)
        return composeRule.onNodeWithContentDescription(description)
    }

    /** The colour [from] in from the start edge of a page's cell, half way down it. */
    private fun colourInside(page: Int, from: Dp): Int {
        val map = cellOf(page).captureToImage().toPixelMap()
        val x = with(composeRule.density) { from.roundToPx() }
        return map[x, map.height / 2].toArgb()
    }
}
