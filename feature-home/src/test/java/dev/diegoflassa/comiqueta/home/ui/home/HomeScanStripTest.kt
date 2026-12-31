package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeBottomAppBarTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The folder scan is a strip with room of its own at the foot of the page (ui_overhaul_plan.md T12). It was a card laid
 * over the top of the page, and it covered the search box for as long as a scan ran.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h960dp-port-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeScanStripTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private var uiState by mutableStateOf(HomeUIState(viewMode = ViewMode.LIST))
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `the search box stays clear of the strip in an upright window`() {
        theStripStandsBelowTheSearchBox()

        // And above the bar, whose raised button it must not cover
        val strip = composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_BANNER).getUnclippedBoundsInRoot()
        val bar = composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY).getUnclippedBoundsInRoot()
        assertThat(strip.bottom.value).isAtMost(bar.top.value)
    }

    @Test
    @Config(qualifiers = "w960dp-h411dp-land-420dpi")
    fun `the search box stays clear of the strip sideways`() = theStripStandsBelowTheSearchBox()

    @Test
    fun `the first comic on screen is the same before and after the strip`() {
        show()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(FIRST_SEEN)
        composeRule.waitForIdle()
        val before = composeRule.onNodeWithText("Comic 8").assertIsDisplayed().getUnclippedBoundsInRoot()

        uiState = uiState.copy(isScanningFolders = true)
        composeRule.waitForIdle()

        val after = composeRule.onNodeWithText("Comic 8").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(after.top.value).isWithin(1f).of(before.top.value)
    }

    @Test
    fun `open, the strip names the folder and the file, and folded it is the progress alone`() {
        show(RUNNING)
        composeRule.onNodeWithText("Folder: Saga").assertIsDisplayed()
        composeRule.onNodeWithText("Processing: Saga 001").assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_PROGRESS, useUnmergedTree = true).assertIsDisplayed()

        uiState = uiState.copy(isScanProgressMinimized = true)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Folder: Saga").assertDoesNotExist()
        composeRule.onNodeWithText("Processing: Saga 001").assertDoesNotExist()
        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_PROGRESS, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `the button that opens the strip is a 48 dp target that sends one intent`() {
        show(RUNNING.copy(isScanProgressMinimized = true))

        composeRule.onNodeWithContentDescription(context.getString(R.string.expand_progress))
            .assertTouchWidthIsEqualTo(48.dp)
            .assertTouchHeightIsEqualTo(48.dp)
            .performClick()

        assertThat(intents).containsExactly(HomeIntent.ToggleScanProgressMinimization)
    }

    @Test
    fun `OK is a 48 dp target`() {
        show(HomeUIState(scanFinished = true, scanFailed = true, scanResultMessage = "Not read"))

        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_DISMISS)
            .assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun `the progress is announced politely`() {
        show(HomeUIState(scanFinished = true, scanFailed = true, scanResultMessage = "Not read"))

        composeRule.onNodeWithText("Not read")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-420dpi")
    fun `a wide window keeps the strip to 640 dp and centres it in the page`() {
        show(RUNNING)

        val strip = composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_BANNER)
            .assertWidthIsEqualTo(640.dp)
            .getUnclippedBoundsInRoot()
        val rail = composeRule.onNodeWithTag(HomeScreenTestTags.NAVIGATION_RAIL).getUnclippedBoundsInRoot()
        val page = composeRule.onRoot().getUnclippedBoundsInRoot()
        assertThat((strip.left - rail.right).value).isWithin(1f).of((page.right - strip.right).value)
    }

    @Test
    fun `no strip is there without a scan`() {
        show()

        assertThat(composeRule.onAllNodesWithTag(HomeScreenTestTags.SCAN_BANNER).fetchSemanticsNodes()).isEmpty()
    }

    private fun theStripStandsBelowTheSearchBox() {
        show(RUNNING)

        val search = composeRule.onNodeWithText(context.getString(R.string.search_comics_placeholder))
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val strip = composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_BANNER).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(search.bottom.value).isAtMost(strip.top.value)
    }

    private fun show(state: HomeUIState = uiState) {
        uiState = state
        composeRule.setContent {
            val comics = rememberPreviewLazyPagingItems(COMICS)
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                ComiquetaThemeContent {
                    HomeScreenContent(
                        state = HomeContentState(uiState, comics, none, none),
                        snackbarHostState = remember { SnackbarHostState() },
                        onIntent = { intents += it },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val FIRST_SEEN = 10
        val COMICS = List(40) { Comic(filePath = "content://comics/$it.cbz", title = "Comic $it") }
        val RUNNING = HomeUIState(
            viewMode = ViewMode.LIST,
            isScanningFolders = true,
            scanProgress = 40,
            currentFolderName = "Saga",
            currentComicName = "Saga 001",
        )
    }
}
