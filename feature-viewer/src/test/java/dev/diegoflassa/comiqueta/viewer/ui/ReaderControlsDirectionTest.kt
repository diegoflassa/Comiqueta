package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.components.PageSlider
import dev.diegoflassa.comiqueta.viewer.ui.components.ThumbnailNavBar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The page slider and the thumbnail strip run the way the comic is read (KI-12 rules 5 and 7), whatever the direction of
 * the phone's own language, and the page number is written the same way for both. At mdpi, so that a pixel is a dp, and
 * with native graphics, so that text is drawn as on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReaderControlsDirectionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val asked = mutableListOf<Int>()

    @Test
    fun `right to left, the slider's left end is the last page and its right end the first`() {
        show { Slider(rightToLeft(MIDDLE)) }

        dragSlider(toTheLeft = true)
        dragSlider(toTheLeft = false)

        assertThat(asked).containsExactly(PAGES - 1, 0).inOrder()
    }

    @Test
    fun `right to left by spreads, each end asks for the first page of its spread`() {
        show { Slider(rightToLeft(MIDDLE, ReadingMode.DOUBLE)) }

        dragSlider(toTheLeft = true)
        dragSlider(toTheLeft = false)

        assertThat(asked).containsExactly(firstPageOf(spreadCount(PAGES) - 1), 0).inOrder()
    }

    @Test
    fun `right to left, the number of a page is drawn as it is left to right`() {
        assertNumberDrawnAlike(ReadingMode.SINGLE, context.getString(R.string.page_count_format, 12, PAGES))
    }

    @Test
    fun `right to left, the numbers of a spread are drawn as they are left to right`() {
        assertNumberDrawnAlike(
            ReadingMode.DOUBLE,
            context.getString(R.string.viewer_components_page_range_format, 11, 12, PAGES)
        )
    }

    @Test
    fun `right to left, page 2 stands left of page 1 in the strip`() {
        show { Strip(rightToLeft(0)) }

        assertThat(cellLeft(1)).isLessThan(cellLeft(0))
    }

    @Test
    fun `right to left, both pages of a spread are ringed and in view, the first on the right`() {
        val state = rightToLeft(11, ReadingMode.DOUBLE)
        val spread = state.pagesOnScreen
        assertThat(spread).hasSize(2)

        show { Strip(state) }

        spread.forEach { cell(it).assertIsSelected().assertIsDisplayed() }
        assertThat(cellLeft(spread[1])).isLessThan(cellLeft(spread[0]))
    }

    @Test
    fun `left to right, a right-to-left phone turns neither the slider nor the strip round`() {
        val state = ViewerUIState(pageCount = PAGES, currentPage = MIDDLE)
        show {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column {
                    Slider(state)
                    Strip(state)
                }
            }
        }

        dragSlider(toTheLeft = true)

        assertThat(asked).containsExactly(0)
        assertThat(cellLeft(MIDDLE)).isLessThan(cellLeft(MIDDLE + 1))
    }

    private fun rightToLeft(page: Int, mode: ReadingMode = ReadingMode.SINGLE) = ViewerUIState(
        pageCount = PAGES,
        currentPage = page,
        readingMode = mode,
        chosenDirection = ReadingDirection.RIGHT_TO_LEFT
    )

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent { ComiquetaThemeContent { content() } }
        composeRule.waitForIdle()
    }

    @Composable
    private fun Slider(state: ViewerUIState) = PageSlider(uiState = state, onPageSelected = { asked += it })

    @Composable
    private fun Strip(state: ViewerUIState) =
        ThumbnailNavBar(uiState = state, onPageSelected = {}, onLoadThumbnail = {})

    /** From the middle of the slider to past one of its ends, and let go. */
    private fun dragSlider(toTheLeft: Boolean) {
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_SLIDER).performTouchInput {
            val side = if (toTheLeft) -1f else 1f
            down(center)
            moveTo(center + Offset(side * width / 4f, 0f))
            moveTo(center + Offset(side * (width / 2f + PAST_THE_END), 0f))
            up()
        }
        composeRule.waitForIdle()
    }

    /**
     * The number says [text] and puts the same picture on screen both ways: drawn in a right-to-left text direction,
     * "12 / 180" would show as "180 / 12". The picture is compared because the text layout that semantics hands out is
     * made from the style alone, without the direction the screen was laid out in.
     */
    private fun assertNumberDrawnAlike(mode: ReadingMode, text: String) {
        var direction by mutableStateOf(ReadingDirection.LEFT_TO_RIGHT)
        show {
            Slider(ViewerUIState(pageCount = PAGES, currentPage = 11, readingMode = mode, chosenDirection = direction))
        }
        val number = composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_NUMBER)
        number.assertTextEquals(text)
        val leftToRight = number.captureToImage().toPixelMap().buffer

        direction = ReadingDirection.RIGHT_TO_LEFT
        composeRule.waitForIdle()

        // Something was drawn, so that two blank pictures cannot pass
        assertThat(leftToRight.toSet().size).isGreaterThan(1)
        assertThat(number.captureToImage().toPixelMap().buffer).isEqualTo(leftToRight)
    }

    private fun cell(page: Int): SemanticsNodeInteraction = composeRule.onNodeWithContentDescription(
        context.getString(R.string.viewer_components_thumbnail_page_desc, page + 1)
    )

    private fun cellLeft(page: Int): Float = cell(page).fetchSemanticsNode().boundsInRoot.left

    private companion object {
        const val PAGES = 180
        const val MIDDLE = 90
        const val PAST_THE_END = 200f
    }
}
