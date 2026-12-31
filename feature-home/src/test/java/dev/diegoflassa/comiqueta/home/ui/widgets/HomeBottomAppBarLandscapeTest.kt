package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenContent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Which one Home has: the bar in every window that is not wider than tall, the rail in the others. Sized by the window's
 * width, the bar took 187 dp of a 411 dp tall screen; at the size it has upright it still left no room for a comic.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeBottomAppBarLandscapeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w960dp-h411dp-land-420dpi")
    fun `a phone on its side has the rail and no bar`() = assertRailAndNoBar()

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun `a tablet on its side has the rail and no bar`() = assertRailAndNoBar()

    @Test
    @Config(qualifiers = "w800dp-h800dp-mdpi")
    fun `a window as wide as tall has the bar and no rail`() = assertBarAndNoRail()

    @Test
    @Config(qualifiers = "w800dp-h1280dp-mdpi")
    fun `a wide window held upright has the bar and no rail`() = assertBarAndNoRail()

    private fun assertRailAndNoBar() {
        show()
        composeRule.onNodeWithTag(HomeScreenTestTags.NAVIGATION_RAIL).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY, useUnmergedTree = true).assertDoesNotExist()
        assertOneOfEachControl()
    }

    private fun assertBarAndNoRail() {
        show()
        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.NAVIGATION_RAIL).assertDoesNotExist()
        assertOneOfEachControl()
    }

    private fun assertOneOfEachControl() {
        (HomeDestination.entries.map { it.testTag } + HomeBottomAppBarTestTags.ACTION).forEach { tag ->
            composeRule.onAllNodesWithTag(tag).assertCountEquals(1)
        }
    }

    private fun show() {
        composeRule.setContent {
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                ComiquetaThemeContent {
                    HomeScreenContent(
                        state = HomeContentState(HomeUIState(), none, none, none),
                        snackbarHostState = remember { SnackbarHostState() },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
