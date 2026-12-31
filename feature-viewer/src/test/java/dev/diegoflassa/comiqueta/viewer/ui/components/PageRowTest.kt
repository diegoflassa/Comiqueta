package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.IntRect
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Where the pages stand, in a window of 600 x 300 px: a page of 100 x 150 px fills its height, 200 px wide. In a pair
 * each used to stand in the middle of its own half, on white paper as wide as the half, with a blank strip between them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w600dp-h300dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PageRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `a page alone fills the height, in the middle`() {
        show(ReadingMode.SINGLE)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(200f, 0f, 400f, 300f))
    }

    @Test
    fun `two pages meet in the middle`() {
        show(ReadingMode.DOUBLE)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(100f, 0f, 300f, 300f))
        assertThat(boundsOfPage(2)).isEqualTo(Rect(300f, 0f, 500f, 300f))
    }

    @Test
    fun `in a window folded like a book two pages stop at the hinge`() {
        show(ReadingMode.DOUBLE, Fold.Book(HINGE))

        assertThat(boundsOfPage(1)).isEqualTo(Rect(90f, 0f, 290f, 300f))
        assertThat(boundsOfPage(2)).isEqualTo(Rect(310f, 0f, 510f, 300f))
    }

    @Test
    fun `the page left over at the end is in the middle`() {
        show(ReadingMode.DOUBLE, pageCount = 1)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(200f, 0f, 400f, 300f))
    }

    @Test
    fun `the page left over at the end stands left of a hinge`() {
        show(ReadingMode.DOUBLE, Fold.Book(HINGE), pageCount = 1)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(90f, 0f, 290f, 300f))
    }

    @Test
    fun `one page at a time lies across the hinge`() {
        show(ReadingMode.SINGLE, Fold.Book(HINGE))

        assertThat(boundsOfPage(1)).isEqualTo(Rect(200f, 0f, 400f, 300f))
    }

    private fun show(mode: ReadingMode, fold: Fold = Fold.None, pageCount: Int = 2) {
        val artwork = Bitmap.createBitmap(100, 150, Bitmap.Config.ARGB_8888).asImageBitmap()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalWindowLayout provides WindowLayout(WidthClass.MEDIUM, HeightClass.COMPACT, isLandscape = true, fold = fold)
            ) {
                ComiquetaThemeContent {
                    ZoomablePage(
                        uiState = ViewerUIState(
                            pageCount = pageCount,
                            readingMode = mode,
                            loadedPages = (0 until pageCount).associateWith { artwork }
                        ),
                        pageIndex = 0,
                        pageCurlState = PageCurlState(initialCurrent = 0),
                        callbacks = PageCallbacks(onTransformChange = {}, onGestureOwnershipChange = {})
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun boundsOfPage(number: Int): Rect =
        composeRule.onNodeWithContentDescription(context.getString(R.string.comic_page_description, number.toString()))
            .fetchSemanticsNode().boundsInRoot

    private companion object {
        val HINGE = IntRect(290, 0, 310, 300)
    }
}
