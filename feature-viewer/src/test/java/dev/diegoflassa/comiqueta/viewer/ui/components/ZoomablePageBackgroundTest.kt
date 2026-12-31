package dev.diegoflassa.comiqueta.viewer.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A page of the paged reader is an opaque sheet the size of the screen: black round the artwork, as the reader is,
 * with white paper under the artwork itself. The page on screen used to have white margins, and the pages either side
 * had none at all, so the page below showed through them during a turn.
 *
 * The window is 200 x 400 px and the artwork a tall strip, so it is drawn 40 px wide down the middle.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w200dp-h400dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ZoomablePageBackgroundTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the page on screen has black margins`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.RED)

        assertThat(drawn.margin).isEqualTo(Color.Black)
        assertThat(drawn.middle).isEqualTo(Color.Red)
    }

    @Test
    fun `a page either side of it has black margins too`() {
        val drawn = draw(current = 1, artwork = android.graphics.Color.RED)

        assertThat(drawn.margin).isEqualTo(Color.Black)
        assertThat(drawn.middle).isEqualTo(Color.Red)
    }

    @Test
    fun `artwork with a transparent background is read on white paper`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.TRANSPARENT)

        assertThat(drawn.margin).isEqualTo(Color.Black)
        assertThat(drawn.middle).isEqualTo(Color.White)
    }

    @Test
    fun `the dark theme changes neither the margins nor the paper`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.TRANSPARENT, darkTheme = true)

        assertThat(drawn.margin).isEqualTo(Color.Black)
        assertThat(drawn.middle).isEqualTo(Color.White)
    }

    @Test
    fun `with the edges matched, the margins take the page's border colour`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.RED, edges = mapOf(0 to Color.Blue))

        assertThat(drawn.margin).isEqualTo(Color.Blue)
        assertThat(drawn.middle).isEqualTo(Color.Red)
    }

    @Test
    fun `until a page's border colour is known, its margins are black`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.RED, edges = emptyMap())

        assertThat(drawn.margin).isEqualTo(Color.Black)
    }

    @Test
    fun `switching the matching off blackens the margins at once, colours still in hand`() {
        val drawn = draw(current = 0, artwork = android.graphics.Color.RED, edges = mapOf(0 to Color.Blue), matching = false)

        assertThat(drawn.margin).isEqualTo(Color.Black)
    }

    private data class Drawn(val margin: Color, val middle: Color)

    /** Draws page 0 of the curl, while the curl stands on page [current], over a colour no page should let through. */
    private fun draw(
        current: Int,
        artwork: Int,
        darkTheme: Boolean = false,
        edges: Map<Int, Color>? = null,
        matching: Boolean = edges != null
    ): Drawn {
        val bitmap = Bitmap.createBitmap(100, 1000, Bitmap.Config.ARGB_8888).apply { eraseColor(artwork) }
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Magenta)
                ) {
                    ZoomablePage(
                        uiState = ViewerUIState(
                            pageCount = 2,
                            loadedPages = mapOf(0 to bitmap.asImageBitmap()),
                            isEdgeMatchingEnabled = matching,
                            pageEdgeColors = edges.orEmpty()
                        ),
                        pageIndex = 0,
                        pageCurlState = PageCurlState(initialCurrent = current),
                        callbacks = PageCallbacks(onTransformChange = {}, onGestureOwnershipChange = {})
                    )
                }
            }
        }
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        return Drawn(margin = pixels[10, pixels.height / 2], middle = pixels[pixels.width / 2, pixels.height / 2])
    }
}
