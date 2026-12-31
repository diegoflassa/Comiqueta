package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A page that could not be shown says so, with a Retry that the page's own tap zones leave alone. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ViewerScreenPageFailureTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var uiState by mutableStateOf(ViewerUIState(pageCount = 10, currentPage = 4, isUiVisible = false))
    private val intents = mutableListOf<ViewerIntent>()

    @Test
    fun `retry asks for the page being read, and neither turns it nor shows the bars`() {
        // The pages either side lie over and under the one being read, failed as well
        uiState = uiState.copy(failedPages = setOf(3, 4, 5))
        show()
        composeRule.onNodeWithText(context.getString(R.string.viewer_components_page_failed)).assertIsDisplayed()
        composeRule.onAllNodesWithTag(ViewerScreenTestTags.PAGE_RETRY_BUTTON).assertCountEquals(1)

        tap(ViewerScreenTestTags.PAGE_RETRY_BUTTON)

        assertThat(asked()).containsExactly(ViewerIntent.RetryPage(4))
    }

    /** The tap zones are there: without this, the test above would pass with taps that reach nothing. */
    @Test
    fun `a tap beside the button is still the page's own`() {
        uiState = uiState.copy(failedPages = setOf(4))
        show()

        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(center.copy(y = height / 5f)) }
        composeRule.waitForIdle()

        assertThat(asked()).containsExactly(ViewerIntent.ToggleUiVisibility)
    }

    @Test
    fun `on a spread the half that failed says so beside the half that is there`() {
        uiState = uiState.copy(
            readingMode = ReadingMode.DOUBLE,
            currentPage = 4,
            failedPages = setOf(4),
            loadedPages = mapOf(5 to ImageBitmap(100, 150))
        )
        show()
        composeRule.onNodeWithContentDescription(context.getString(R.string.comic_page_description, 6)).assertIsDisplayed()

        // The left half's button stands where a tap turns the page back
        tap(ViewerScreenTestTags.PAGE_RETRY_BUTTON)

        assertThat(asked()).containsExactly(ViewerIntent.RetryPage(4))
    }

    @Test
    fun `in a webtoon retry asks for its own page and does not show the bars`() {
        uiState = uiState.copy(readingMode = ReadingMode.WEBTOON, currentPage = 0, failedPages = setOf(0))
        show()

        tap(ViewerScreenTestTags.PAGE_RETRY_BUTTON)

        assertThat(asked()).containsExactly(ViewerIntent.RetryPage(0))
    }

    private fun show() {
        composeRule.setContent {
            ComiquetaThemeContent {
                ViewerScreenContent(uiState = uiState, onBack = {}, onIntent = { intents.add(it) })
            }
        }
        composeRule.waitForIdle()
        intents.clear()
    }

    private fun tap(tag: String) {
        composeRule.onNodeWithTag(tag).performTouchInput { click(center) }
        composeRule.waitForIdle()
    }

    /** What a tap asked for: a zoom put back to fit and a webtoon's list saying what it shows are not asked by one. */
    private fun asked(): List<ViewerIntent> =
        intents.filterNot { it is ViewerIntent.UpdateZoom || it is ViewerIntent.PagesOnScreen }
}
