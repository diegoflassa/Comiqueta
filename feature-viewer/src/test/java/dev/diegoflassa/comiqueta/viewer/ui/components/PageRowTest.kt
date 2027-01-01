package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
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
    private var phoneDirection by mutableStateOf(LayoutDirection.Ltr)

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

    @Test
    fun `right to left the first page is on the right, whatever the direction of the phone`() {
        show(ReadingMode.DOUBLE, direction = ReadingDirection.RIGHT_TO_LEFT)
        for (phone in LayoutDirection.entries) {
            turnPhone(phone)

            assertThat(boundsOfPage(1)).isEqualTo(Rect(300f, 0f, 500f, 300f))
            assertThat(boundsOfPage(2)).isEqualTo(Rect(100f, 0f, 300f, 300f))
        }
    }

    @Test
    fun `right to left two pages stop at the hinge, the first on its right`() {
        show(ReadingMode.DOUBLE, Fold.Book(HINGE), direction = ReadingDirection.RIGHT_TO_LEFT)
        for (phone in LayoutDirection.entries) {
            turnPhone(phone)

            assertThat(boundsOfPage(1)).isEqualTo(Rect(310f, 0f, 510f, 300f))
            assertThat(boundsOfPage(2)).isEqualTo(Rect(90f, 0f, 290f, 300f))
        }
    }

    @Test
    fun `right to left the page left over stands right of a hinge`() {
        show(ReadingMode.DOUBLE, Fold.Book(HINGE), pageCount = 1, direction = ReadingDirection.RIGHT_TO_LEFT)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(310f, 0f, 510f, 300f))
    }

    @Test
    fun `right to left the page left over is in the middle without a hinge`() {
        show(ReadingMode.DOUBLE, pageCount = 1, direction = ReadingDirection.RIGHT_TO_LEFT)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(200f, 0f, 400f, 300f))
    }

    @Test
    fun `left to right a right-to-left phone does not turn the pages round`() {
        show(ReadingMode.DOUBLE, Fold.Book(HINGE))
        turnPhone(LayoutDirection.Rtl)

        assertThat(boundsOfPage(1)).isEqualTo(Rect(90f, 0f, 290f, 300f))
        assertThat(boundsOfPage(2)).isEqualTo(Rect(310f, 0f, 510f, 300f))
    }

    @Test
    fun `right to left a screen reader still reads the first page first`() {
        show(ReadingMode.DOUBLE, direction = ReadingDirection.RIGHT_TO_LEFT)

        val (first, second) = listOf(1, 2).map { number -> checkNotNull(nodeOfPage(number).parent).config }

        // An index counts only on a group, and only among the nodes of the group round it
        assertThat(listOf(first, second).map { it[SemanticsProperties.IsTraversalGroup] }).containsExactly(true, true)
        assertThat(first[SemanticsProperties.TraversalIndex]).isLessThan(second[SemanticsProperties.TraversalIndex])
    }

    private fun turnPhone(direction: LayoutDirection) {
        phoneDirection = direction
        composeRule.waitForIdle()
    }

    private fun show(
        mode: ReadingMode,
        fold: Fold = Fold.None,
        pageCount: Int = 2,
        direction: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT
    ) {
        val artwork = Bitmap.createBitmap(100, 150, Bitmap.Config.ARGB_8888).asImageBitmap()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalWindowLayout provides WindowLayout(WidthClass.MEDIUM, HeightClass.COMPACT, isLandscape = true, fold = fold),
                LocalLayoutDirection provides phoneDirection
            ) {
                ComiquetaThemeContent {
                    ZoomablePage(
                        uiState = ViewerUIState(
                            pageCount = pageCount,
                            readingMode = mode,
                            chosenDirection = direction,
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

    private fun boundsOfPage(number: Int): Rect = nodeOfPage(number).boundsInRoot

    private fun nodeOfPage(number: Int): SemanticsNode =
        composeRule.onNodeWithContentDescription(context.getString(R.string.comic_page_description, number.toString()))
            .fetchSemanticsNode()

    private companion object {
        val HINGE = IntRect(290, 0, 310, 300)
    }
}
