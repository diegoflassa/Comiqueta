package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The library grid takes its column count from the window's width in dp: as many covers as fit at 112 dp or more, three
 * at least, and 1200 dp of them at most. It once read the width in pixels as dp, so a phone, 411 dp wide and 1080 px,
 * got the five columns meant for a large tablet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsContentGridTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    private var uiState by mutableStateOf(HomeUIState())

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `a small phone shows three covers to a row`() = assertCoversInARow(3)

    @Test
    @Config(qualifiers = "w411dp-h915dp-420dpi")
    fun `a phone shows three covers to a row`() = assertCoversInARow(3)

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun `a small tablet shows four covers to a row`() = assertCoversInARow(4)

    @Test
    @Config(qualifiers = "w840dp-h1000dp-xhdpi")
    fun `a tablet shows six covers to a row`() = assertCoversInARow(6)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun `a wide window shows ten covers to a row`() = assertCoversInARow(10)

    /** The list and the grid are one container with the same items, so the change keeps the place in them. */
    @Test
    @Config(qualifiers = "w411dp-h915dp-420dpi")
    fun `changing the view keeps the comic that was on top`() {
        // A tab of its own has no shelves: the search box and the header come before the comics
        uiState = HomeUIState(currentBottomNavItem = BottomNavItems.READ)
        show(comicCount = 40)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(ITEMS_BEFORE_COMICS + TOP_COMIC)
        composeRule.onNodeWithText("Comic $TOP_COMIC").assertIsDisplayed()

        uiState = uiState.copy(viewMode = ViewMode.GRID)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Comic $TOP_COMIC").assertIsDisplayed()

        uiState = uiState.copy(viewMode = ViewMode.LIST)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Comic $TOP_COMIC").assertIsDisplayed()
    }

    /** The layout is the ViewModel's state, so the tap on the grid button goes through one, as on Home. */
    private fun assertCoversInARow(expected: Int) {
        show(comicCount = COMICS)
        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_grid_description)).performClick()
        composeRule.waitForIdle()

        assertThat(coversInFirstRow()).isEqualTo(expected)
    }

    private fun show(comicCount: Int) {
        val comics = List(comicCount) { Comic(filePath = "content://comics/$it.cbz", title = "Comic $it") }
        composeRule.setContent {
            val all = remember { MutableStateFlow(PagingData.from(comics)) }.collectAsLazyPagingItems()
            val none = remember { MutableStateFlow(PagingData.from(emptyList<Comic>())) }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = uiState,
                        comics = all,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    windowLayout = rememberWindowLayout(),
                    onIntent = { if (it is HomeIntent.ViewModeChanged) uiState = uiState.copy(viewMode = it.viewMode) }
                )
            }
        }
        composeRule.waitForIdle()
    }

    /** Titles of one row can be a pixel apart, so a row is what starts above the first title's end. */
    private fun coversInFirstRow(): Int {
        val titles = (0 until COMICS).mapNotNull { index ->
            composeRule.onAllNodesWithText("Comic $index", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .firstOrNull()
                ?.boundsInRoot
        }
        // A title composed beyond the screen's foot reports empty bounds
        return titles.filterNot { it.isEmpty }.count { it.top < titles.first().bottom }
    }

    private companion object {
        const val COMICS = 12
        const val TOP_COMIC = 9
        const val ITEMS_BEFORE_COMICS = 2
    }
}
