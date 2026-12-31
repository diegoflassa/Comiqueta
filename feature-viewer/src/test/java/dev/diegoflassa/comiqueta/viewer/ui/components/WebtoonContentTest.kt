package dev.diegoflassa.comiqueta.viewer.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The page the webtoon reader reports is what the reading position is saved from (KI-08): the page the reader scrolled
 * to, against the page the viewer is on now, and nothing when the viewer itself moved the list. The end of the list
 * stands for the last page, which may be too short to ever be the page at the top.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WebtoonContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var currentPage by mutableIntStateOf(0)
    private var loadedPages by mutableStateOf(emptyMap<Int, ImageBitmap>())
    private val reported = mutableListOf<Int>()
    private val onScreen = mutableListOf<IntRange>()
    private val turnedByReader = mutableListOf<Boolean>()

    @Test
    fun `scrolling reports the page at the top`() {
        show(openOn = 0)

        scrollTo(3)

        assertThat(reported).containsExactly(3)
    }

    @Test
    fun `opening on a saved page reports nothing until the reader scrolls`() {
        show(openOn = 6)
        assertThat(reported).isEmpty()

        scrollTo(2)

        assertThat(reported).containsExactly(2)
    }

    @Test
    fun `a page reached by dragging the list counts as turned by the reader`() {
        show(openOn = 0, pages = (0..LAST_PAGE).associateWith { shortPage() })

        composeRule.onNode(hasScrollAction()).performTouchInput { swipeUp() }
        composeRule.waitForIdle()

        assertThat(turnedByReader).isNotEmpty()
        assertThat(turnedByReader).doesNotContain(false)
    }

    @Test
    fun `a page the list reaches without a drag is not the reader's turn`() {
        show(openOn = 0, pages = (0..LAST_PAGE).associateWith { shortPage() })

        scrollTo(3)

        assertThat(turnedByReader).containsExactly(false)
    }

    @Test
    fun `a page the viewer moves to is not reported back`() {
        show(openOn = 0)

        currentPage = 5
        composeRule.waitForIdle()

        assertThat(reported).isEmpty()
    }

    @Test
    fun `scrolling back to the page the reader opened on is reported`() {
        show(openOn = 0)
        currentPage = 5
        composeRule.waitForIdle()

        scrollTo(0)

        assertThat(reported).containsExactly(0)
    }

    @Test
    fun `every page on screen is named, not only the one at the top`() {
        show(openOn = 0, pages = (0..LAST_PAGE).associateWith { shortPage() })

        assertThat(onScreen.last()).isEqualTo(0..4)

        scrollTo(3)

        assertThat(onScreen.last()).isEqualTo(3..7)
    }

    @Test
    fun `the end of the list reports a last page too short to reach the top`() {
        show(openOn = 0, pages = comicWithShortLastPage())

        scrollTo(LAST_PAGE)

        assertThat(reported).containsExactly(LAST_PAGE)
    }

    @Test
    fun `a comic shorter than the screen reports its last page once its pages are shown`() {
        show(openOn = 0, pageCount = 2)
        assertThat(reported).isEmpty()

        loadedPages = mapOf(0 to shortPage(), 1 to shortPage())
        composeRule.waitForIdle()

        assertThat(reported).containsExactly(1)
    }

    @Test
    @Config(qualifiers = "h1200dp")
    fun `placeholders that fit the screen report nothing`() {
        show(openOn = 0, pageCount = 2)

        assertThat(reported).isEmpty()
    }

    @Test
    fun `a comic opened on a short last page stays on it`() {
        show(openOn = LAST_PAGE, pages = comicWithShortLastPage())

        assertThat(reported).isEmpty()
    }

    @Test
    fun `a comic opened on its last page shows it once its pages arrive`() {
        show(openOn = LAST_PAGE)

        // A long strip before it, as webtoons have: enough to push the saved page off the screen
        loadedPages = mapOf(LAST_PAGE - 1 to page(STRIP_PAGE_HEIGHT), LAST_PAGE to shortPage())
        composeRule.waitForIdle()

        assertThat(reported).isEmpty()
        composeRule.onNodeWithContentDescription(description(LAST_PAGE)).assertIsDisplayed()
    }

    @Test
    fun `leaving the end inside the same top page reports that page again`() {
        show(openOn = 0, pages = comicWithShortLastPage())
        scrollTo(LAST_PAGE)

        scrollTo(LAST_PAGE - 1)

        assertThat(reported).containsExactly(LAST_PAGE, LAST_PAGE - 1).inOrder()
    }

    @Test
    fun `a jump away from the end is not undone when the pages there are dropped`() {
        show(openOn = 0, pages = comicWithShortLastPage())
        scrollTo(LAST_PAGE)
        reported.clear()

        composeRule.runOnIdle {
            currentPage = 0
            loadedPages = mapOf(0 to tallPage(), 1 to tallPage())
        }
        composeRule.waitForIdle()

        assertThat(reported).isEmpty()
    }

    @Test
    fun `the pages follow one another with nothing between them, a short one included`() {
        show(openOn = 0, pageCount = 3, pages = mapOf(0 to shortPage(), 1 to page(SHORT_PAGE_HEIGHT / 2), 2 to shortPage()))

        assertThat(listOf(0, 1, 2).map(::boundsOf)).containsExactly(
            Rect(0f, 0f, 320f, 100f),
            Rect(0f, 100f, 320f, 150f),
            Rect(0f, 150f, 320f, 250f)
        ).inOrder()
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp-mdpi")
    fun `on a wide screen the strip stops at its own width, in the middle`() {
        show(openOn = 0, pageCount = 1, pages = mapOf(0 to shortPage()))

        assertThat(boundsOf(0)).isEqualTo(Rect(240f, 0f, 960f, 225f))
    }

    // The list takes the taps, so in the merged tree every page's description is the list's own
    private fun boundsOf(page: Int): Rect =
        composeRule.onNodeWithContentDescription(description(page), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun comicWithShortLastPage() = (0..LAST_PAGE).associateWith { if (it == LAST_PAGE) shortPage() else tallPage() }

    private fun tallPage() = page(TALL_PAGE_HEIGHT)

    private fun shortPage() = page(SHORT_PAGE_HEIGHT)

    // Compose's own ImageBitmap factory yields no bitmap under Robolectric
    private fun page(height: Int) = Bitmap.createBitmap(PAGE_WIDTH, height, Bitmap.Config.ARGB_8888).asImageBitmap()

    private fun description(page: Int) =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(R.string.comic_page_description, page + 1)

    private fun show(openOn: Int, pageCount: Int = PAGE_COUNT, pages: Map<Int, ImageBitmap> = emptyMap()) {
        currentPage = openOn
        loadedPages = pages
        composeRule.setContent {
            ComiquetaThemeContent {
                WebtoonContent(
                    uiState = ViewerUIState(pageCount = pageCount, currentPage = currentPage, loadedPages = loadedPages),
                    onPageSelected = { page, byReader ->
                        reported += page
                        turnedByReader += byReader
                        currentPage = page
                    },
                    onPagesOnScreen = { onScreen += it },
                    onToggleUi = {},
                    onRetryPage = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun scrollTo(page: Int) {
        composeRule.onNode(hasScrollAction()).performScrollToIndex(page)
        composeRule.waitForIdle()
    }

    private companion object {
        const val PAGE_COUNT = 10
        const val LAST_PAGE = PAGE_COUNT - 1

        // The default Robolectric screen is 320 x 470 dp: a tall page fills it, a short one does not
        const val PAGE_WIDTH = 320
        const val TALL_PAGE_HEIGHT = 600
        const val SHORT_PAGE_HEIGHT = 100
        const val STRIP_PAGE_HEIGHT = 2000
    }
}
