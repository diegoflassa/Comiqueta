package dev.diegoflassa.comiqueta.viewer.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection.LEFT_TO_RIGHT
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection.RIGHT_TO_LEFT
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * The page curl turns the way the comic is read (KI-12 rule 18). Right to left, the taps, the drags and the edge the page
 * lifts from change sides, and the page itself does not. At mdpi, 400 x 800 px, which a page of 100 x 200 fills.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CurlPagesDirectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var uiState by mutableStateOf(
        ViewerUIState(
            pageCount = PAGES,
            currentPage = 4,
            loadedPages = (0 until PAGES).associateWith { artwork(PAGE_COLORS[it % PAGE_COLORS.size]) }
        )
    )
    private val intents = mutableListOf<ViewerIntent>()
    private var sounds = 0

    @Test
    fun `left to right, the left of the page turns back and the right turns forward`() {
        show(LEFT_TO_RIGHT)

        assertThat(pageAfter { tapAt(LEFT_ZONE) }).isEqualTo(3)
        assertThat(pageAfter { tapAt(RIGHT_ZONE) }).isEqualTo(4)
        assertThat(pageAfter { drag(from = RIGHT, to = LEFT) }).isEqualTo(5)
        assertThat(pageAfter { drag(from = LEFT, to = RIGHT) }).isEqualTo(4)
    }

    @Test
    fun `right to left, the left of the page turns forward and the right turns back`() {
        show(RIGHT_TO_LEFT)

        assertThat(pageAfter { tapAt(LEFT_ZONE) }).isEqualTo(5)
        assertThat(pageAfter { tapAt(RIGHT_ZONE) }).isEqualTo(4)
        assertThat(pageAfter { drag(from = LEFT, to = RIGHT) }).isEqualTo(5)
        assertThat(pageAfter { drag(from = RIGHT, to = LEFT) }).isEqualTo(4)
    }

    @Test
    fun `right to left, a pair at a time, a tap and a drag turn a pair`() {
        uiState = uiState.copy(readingMode = ReadingMode.DOUBLE)
        show(RIGHT_TO_LEFT)

        assertThat(pageAfter { tapAt(LEFT_ZONE) }).isEqualTo(6)
        assertThat(pageAfter { drag(from = RIGHT, to = LEFT) }).isEqualTo(4)
        assertThat(pageAfter { drag(from = RIGHT, to = LEFT) }).isEqualTo(2)
    }

    @Test
    fun `right to left, the middle shows or hides the bars and turns nothing`() {
        show(RIGHT_TO_LEFT)

        listOf(LEFT_ZONE + JUST_PAST, 0.5f, RIGHT_ZONE - JUST_PAST).forEach(::tapAt)

        assertThat(turns()).isEmpty()
        assertThat(intents.count { it == ViewerIntent.ToggleUiVisibility }).isEqualTo(3)
    }

    @Test
    fun `right to left, there is no way back from the first page nor on from the last`() {
        uiState = uiState.copy(currentPage = 0)
        show(RIGHT_TO_LEFT)
        assertThat(pageAfter { drag(from = RIGHT, to = LEFT) }).isEqualTo(0)
        assertThat(pageAfter { tapAt(RIGHT_ZONE) }).isEqualTo(0)

        uiState = uiState.copy(currentPage = PAGES - 1)
        composeRule.waitForIdle()
        assertThat(pageAfter { drag(from = LEFT, to = RIGHT) }).isEqualTo(PAGES - 1)
        assertThat(turns()).isEmpty()
    }

    @Test
    fun `right to left, a turn sounds once`() {
        show(RIGHT_TO_LEFT)

        tapAt(LEFT_ZONE)
        assertThat(sounds).isEqualTo(1)

        drag(from = RIGHT, to = LEFT)
        assertThat(sounds).isEqualTo(2)
    }

    @Test
    fun `right to left, what is on the page is not mirrored`() {
        uiState = uiState.copy(loadedPages = mapOf(4 to artwork(left = Color.Red, right = Color.Blue)))
        show(RIGHT_TO_LEFT)

        val screen = screen()

        assertThat(screen[100, MIDDLE_Y]).isEqualTo(Color.Red)
        assertThat(screen[300, MIDDLE_Y]).isEqualTo(Color.Blue)
    }

    @Test
    fun `right to left, the page lifts from its left edge`() {
        show(RIGHT_TO_LEFT)

        holdADragFrom(LEFT, to = 0.25f)
        val screen = screen()

        assertThat(screen[2, MIDDLE_Y]).isEqualTo(PAGE_COLORS[5])
        assertThat(screen[WIDTH - 2, MIDDLE_Y]).isEqualTo(PAGE_COLORS[4])
    }

    /** The pages are of one colour each, so that only the curl, its back page and its shadow have a side. */
    @Test
    fun `half turned, right to left is the mirror image of left to right`() {
        showInTheReader(LEFT_TO_RIGHT)
        holdADragFrom(RIGHT, to = 0.6f)
        val leftToRight = screen()
        letGo()

        uiState = uiState.copy(currentPage = 4, chosenDirection = RIGHT_TO_LEFT)
        composeRule.waitForIdle()
        holdADragFrom(LEFT, to = 0.4f)
        val rightToLeft = screen()

        // Something is turned: the two pages, the back of the one in hand and its shadow
        assertThat((0 until WIDTH).map { leftToRight[it, MIDDLE_Y] }.toSet().size).isGreaterThan(3)
        for (y in listOf(1, MIDDLE_Y, HEIGHT - 2)) {
            for (x in 0 until WIDTH) {
                assertWithMessage("at $x, $y").that(rightToLeft[x, y].isCloseTo(leftToRight[WIDTH - 1 - x, y])).isTrue()
            }
        }
    }

    @Test
    fun `right to left, a zoomed page follows the finger and is not turned`() {
        uiState = uiState.copy(
            zoomScale = 2f,
            loadedPages = mapOf(4 to artwork(left = Color.Red, right = Color.Blue))
        )
        show(RIGHT_TO_LEFT, isNavigationLocked = true)
        assertThat(screen()[250, MIDDLE_Y]).isEqualTo(Color.Blue)

        drag(from = 0.3f, to = 0.6f)

        // The line between the two colours went right with the finger, past where it was blue
        assertThat(screen()[250, MIDDLE_Y]).isEqualTo(Color.Red)
        assertThat(intents.filterIsInstance<ViewerIntent.UpdateZoom>().last().offsetX).isGreaterThan(50f)
        assertThat(turns()).isEmpty()
    }

    @Test
    fun `right to left, retry on the first page of a pair is on the right and turns nothing`() {
        uiState = uiState.copy(
            readingMode = ReadingMode.DOUBLE,
            failedPages = setOf(4),
            loadedPages = uiState.loadedPages - 4
        )
        show(RIGHT_TO_LEFT)
        val retry = composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_RETRY_BUTTON)
        assertThat(retry.fetchSemanticsNode().boundsInRoot.left).isAtLeast(WIDTH / 2f)

        retry.performTouchInput { click(center) }
        composeRule.waitForIdle()

        assertThat(intents.filterNot { it is ViewerIntent.UpdateZoom }).containsExactly(ViewerIntent.RetryPage(4))
    }

    @Test
    fun `a turn begun in one direction ends with it`() {
        showInTheReader(LEFT_TO_RIGHT)
        holdADragFrom(RIGHT, to = 0.6f)

        uiState = uiState.copy(chosenDirection = RIGHT_TO_LEFT)
        composeRule.waitForIdle()
        val screen = screen()
        letGo()

        val acrossThePage = (2 until WIDTH step 9).map { screen[it, MIDDLE_Y] }.toSet()
        assertThat(acrossThePage).containsExactly(PAGE_COLORS[4])
        assertThat(turns()).isEmpty()
    }

    private fun show(direction: ReadingDirection, isNavigationLocked: Boolean = false) = setContent(direction) {
        CurlPages(
            uiState = uiState,
            isNavigationLocked = isNavigationLocked,
            onIntent = ::reduce,
            onGestureOwnershipChange = {},
            turnSound = { sounds++ }
        )
    }

    /** As [show], with what the reader puts round the pages: another direction there is another curl. */
    private fun showInTheReader(direction: ReadingDirection) = setContent(direction) {
        ViewerBody(
            uiState = uiState,
            isNavigationLocked = false,
            onIntent = ::reduce,
            back = BackAction(isEnabled = true, onClick = {}),
            onGestureOwnershipChange = {}
        )
    }

    private fun setContent(direction: ReadingDirection, content: @Composable () -> Unit) {
        uiState = uiState.copy(chosenDirection = direction, isPageFlipSoundEnabled = true)
        composeRule.setContent { ComiquetaThemeContent { content() } }
        composeRule.waitForIdle()
    }

    private fun reduce(intent: ViewerIntent) {
        intents += intent
        if (intent is ViewerIntent.GoToPage) uiState = uiState.copy(currentPage = intent.pageNumber)
    }

    private fun turns() = intents.filterIsInstance<ViewerIntent.GoToPage>()

    private fun pageAfter(gesture: () -> Unit): Int {
        gesture()
        return uiState.currentPage
    }

    private fun tapAt(share: Float) {
        composeRule.onRoot().performTouchInput { click(Offset(width * share, height / 2f)) }
        composeRule.waitForIdle()
    }

    private fun drag(from: Float, to: Float) {
        composeRule.onRoot().performTouchInput {
            swipe(Offset(width * from, height / 2f), Offset(width * to, height / 2f), durationMillis = 300)
        }
        composeRule.waitForIdle()
    }

    /** A drag whose finger is still down. */
    private fun holdADragFrom(from: Float, to: Float) {
        composeRule.onRoot().performTouchInput {
            down(Offset(width * from, height / 2f))
            for (step in 1..DRAG_STEPS) moveTo(Offset(width * (from + (to - from) * step / DRAG_STEPS), height / 2f))
        }
        composeRule.waitForIdle()
    }

    private fun letGo() {
        composeRule.onRoot().performTouchInput { cancel() }
        composeRule.waitForIdle()
    }

    private fun screen(): PixelMap = composeRule.onRoot().captureToImage().toPixelMap()

    private fun Color.isCloseTo(other: Color): Boolean =
        listOf(red - other.red, green - other.green, blue - other.blue).all { abs(it) < 0.02f }

    private companion object {
        const val PAGES = 10
        const val WIDTH = 400
        const val HEIGHT = 800
        const val MIDDLE_Y = HEIGHT / 2

        // Where a drag starts or ends
        const val LEFT = 0.05f
        const val RIGHT = 0.95f

        // Just inside the 30 % on each side that turn the page, and the step from there into the middle
        const val LEFT_ZONE = 0.29f
        const val RIGHT_ZONE = 0.71f
        const val JUST_PAST = 0.02f
        const val DRAG_STEPS = 8
        val PAGE_COLORS = listOf(Color.Red, Color.Green, Color.Blue, Color.Cyan, Color.Yellow, Color.Magenta)

        fun artwork(left: Color, right: Color = left): ImageBitmap =
            Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888).apply {
                setPixels(IntArray(100 * 200) { if (it % 100 < 50) left.toArgb() else right.toArgb() }, 0, 100, 0, 0, 100, 200)
            }.asImageBitmap()
    }
}
