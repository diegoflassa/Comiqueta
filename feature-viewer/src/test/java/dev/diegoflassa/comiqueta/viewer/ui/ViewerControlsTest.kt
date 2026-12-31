package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The reader's controls: the page slider, the bars in each window, and the screen that stays on while a comic is read.
 * At mdpi, so that a pixel is a dp, and with native graphics, so that text is as wide as it is on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ViewerControlsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var uiState by mutableStateOf(ViewerUIState(comicTitle = "Saga", pageCount = PAGES))
    private var isOnScreen by mutableStateOf(true)
    private val intents = mutableListOf<ViewerIntent>()
    private val snackbarHostState = SnackbarHostState()
    private lateinit var view: View
    private lateinit var scope: CoroutineScope

    /** A message still up when a test ends is carried into the next one. */
    @After
    fun tearDown() {
        composeRule.runOnUiThread { snackbarHostState.currentSnackbarData?.dismiss() }
    }

    @Test
    fun `from the first page to the last takes one drag, which asks for one page on release`() {
        show()
        val slider = composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_SLIDER)

        slider.performTouchInput {
            down(centerLeft + Offset(ON_THE_THUMB, 0f))
            moveTo(centerLeft + Offset(width / 4f, 0f))
            moveTo(center)
        }
        composeRule.waitForIdle()
        assertThat(pagesAskedFor()).isEmpty()
        // The number goes with the finger, though the page has not moved
        composeRule.onNodeWithText(pageOf(1)).assertDoesNotExist()

        slider.performTouchInput {
            moveTo(centerRight + Offset(PAST_THE_END, 0f))
            up()
        }
        composeRule.waitForIdle()

        assertThat(pagesAskedFor()).containsExactly(PAGES - 1)
    }

    @Test
    fun `two pages at a time, the number is the pair and the slider steps by pairs`() {
        uiState = uiState.copy(readingMode = ReadingMode.DOUBLE, currentPage = 11)
        show()

        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_NUMBER)
            .assertTextEquals(context.getString(R.string.viewer_components_page_range_format, 11, 12, PAGES))

        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_SLIDER).performTouchInput {
            down(center)
            moveTo(center + Offset(width / 4f, 0f))
            moveTo(centerRight + Offset(PAST_THE_END, 0f))
            up()
        }
        composeRule.waitForIdle()

        assertThat(pagesAskedFor()).containsExactly(PAGES - 2)
    }

    @Test
    fun `a comic of one page has its number and no slider`() {
        uiState = uiState.copy(pageCount = 1)
        show()

        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_SLIDER).assertDoesNotExist()
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_NUMBER).assertTextEquals(context.getString(R.string.page_count_format, 1, 1))
    }

    @Test
    fun `a long title is one line at twice the font size, and is still read whole`() {
        val title = "The League of Extraordinary Gentlemen, Volume Two, Number Six: You Should See Me Dance"
        uiState = uiState.copy(comicTitle = title)
        show(fontScale = 2f)

        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(title, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> check(read(layouts)) }

        assertThat(layouts.single().lineCount).isEqualTo(1)
        assertThat(layouts.single().isLineEllipsized(0)).isTrue()
    }

    @Test
    fun `the screen stays on while a comic is read, and not once the reader is left`() {
        show()
        composeRule.runOnIdle { assertThat(view.keepScreenOn).isTrue() }

        isOnScreen = false

        composeRule.runOnIdle { assertThat(view.keepScreenOn).isFalse() }
    }

    @Test
    fun `a comic still opening, or one that did not open, lets the screen go off`() {
        uiState = ViewerUIState()
        show()
        composeRule.runOnIdle { assertThat(view.keepScreenOn).isFalse() }

        uiState = ViewerUIState(openError = "gone")

        composeRule.runOnIdle { assertThat(view.keepScreenOn).isFalse() }
    }

    @Test
    fun `the screen is let go when the reader is no longer in front`() {
        show()
        composeRule.runOnIdle { assertThat(view.keepScreenOn).isTrue() }

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)

        composeRule.runOnIdle { assertThat(view.keepScreenOn).isFalse() }
    }

    @Test
    fun `a tap on a bar does not reach the page`() {
        show()
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(center) }
        composeRule.waitForIdle()
        assertThat(intents).contains(ViewerIntent.ToggleUiVisibility)
        intents.clear()

        // Under the thumbnails, between the two sides: a place with no control of its own
        composeRule.onNodeWithTag(ViewerScreenTestTags.BOTTOM_BAR).performTouchInput { click(bottomCenter - Offset(0f, 2f)) }
        composeRule.waitForIdle()

        assertThat(intents.filterNot { it is ViewerIntent.LoadThumbnail }).isEmpty()
    }

    @Test
    fun `a message is shown above the bottom bar`() {
        show()

        composeRule.runOnUiThread {
            scope.launch { snackbarHostState.showSnackbar(MESSAGE, duration = SnackbarDuration.Indefinite) }
        }
        composeRule.waitForIdle()

        val message = composeRule.onNodeWithText(MESSAGE).fetchSemanticsNode().boundsInRoot
        assertThat(message.bottom).isAtMost(boundsOf(ViewerScreenTestTags.BOTTOM_BAR).top)
    }

    @Test
    fun `half open, the page is above the fold and the controls stay below it with the bars hidden`() {
        uiState = uiState.copy(isUiVisible = false)
        show(layout = windowOf(fold = Fold.Tabletop(IntRect(0, HINGE_TOP, 400, HINGE_BOTTOM))))

        assertThat(boundsOf(ViewerScreenTestTags.PAGE_AREA).bottom).isEqualTo(HINGE_TOP.toFloat())
        assertThat(boundsOf(ViewerScreenTestTags.BOTTOM_BAR).top).isAtLeast(HINGE_BOTTOM.toFloat())
        composeRule.onNodeWithTag(ViewerScreenTestTags.TOP_BAR).assertDoesNotExist()
    }

    @Test
    fun `in a short window the slider and the thumbnails share a row`() {
        show(layout = windowOf(heightClass = HeightClass.COMPACT))

        val bar = boundsOf(ViewerScreenTestTags.BOTTOM_BAR)
        assertThat(boundsOf(ViewerScreenTestTags.PAGE_NUMBER).right).isAtMost(bar.width / 2)
    }

    @Test
    fun `with height to spare the slider has a row of its own`() {
        show()

        val bar = boundsOf(ViewerScreenTestTags.BOTTOM_BAR)
        assertThat(boundsOf(ViewerScreenTestTags.PAGE_NUMBER).right).isGreaterThan(bar.width / 2)
    }

    @Test
    fun `the bar reaches the foot of the window, with its controls clear of the navigation bar`() {
        show()
        composeRule.runOnUiThread {
            val content = composeRule.activity.findViewById<ViewGroup>(android.R.id.content)
            ViewCompat.dispatchApplyWindowInsets(
                content.getChildAt(0),
                WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR_PX))
                    .build()
            )
        }
        composeRule.waitForIdle()

        val screen = boundsOf(ViewerScreenTestTags.ROOT)
        assertThat(boundsOf(ViewerScreenTestTags.BOTTOM_BAR).bottom).isEqualTo(screen.bottom)
        assertThat(boundsOf(ViewerScreenTestTags.PAGE_SLIDER).bottom).isAtMost(screen.bottom - NAVIGATION_BAR_PX)
    }

    private fun show(layout: WindowLayout = windowOf(), fontScale: Float = 1f) {
        composeRule.setContent {
            view = LocalView.current
            scope = rememberCoroutineScope()
            CompositionLocalProvider(
                LocalWindowLayout provides layout,
                LocalDensity provides Density(LocalDensity.current.density, fontScale)
            ) {
                ComiquetaThemeContent { Reader() }
            }
        }
        composeRule.waitForIdle()
    }

    @Composable
    private fun Reader() {
        if (isOnScreen) {
            ViewerScreenContent(
                uiState = uiState,
                onBack = {},
                onIntent = { intents.add(it) },
                snackbarHostState = snackbarHostState
            )
        }
    }

    private fun windowOf(heightClass: HeightClass = HeightClass.MEDIUM, fold: Fold = Fold.None) =
        WindowLayout(WidthClass.COMPACT, heightClass, isLandscape = false, fold = fold)

    private fun pagesAskedFor(): List<Int> = intents.filterIsInstance<ViewerIntent.GoToPage>().map { it.pageNumber }

    private fun pageOf(page: Int): String = context.getString(R.string.page_count_format, page, PAGES)

    private fun boundsOf(tag: String): Rect = composeRule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private companion object {
        const val PAGES = 180
        const val PAST_THE_END = 200f

        // Where the thumb is on the first page, from the left of the slider's own bounds
        const val ON_THE_THUMB = 20f
        const val HINGE_TOP = 400
        const val HINGE_BOTTOM = 424
        const val NAVIGATION_BAR_PX = 48
        const val MESSAGE = "Saved as cover"
    }
}
