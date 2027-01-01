package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntRect
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeListState
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * In a window folded like a book, Home's search box and shelf covers lay across the hinge. Latest comics and the search
 * box now stand left of it, favorites right of it. What the list says in place of its comics, and the scan strip, stand
 * left of it too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h900dp-mdpi")
class HomeBookFoldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `the shelves stand one on each side of the hinge`() {
        showPage(bookWindow())

        val latest = header(R.string.latest_comics_section_title)
        val favorites = header(R.string.favorite_comics_section_title)
        assertThat(latest.right).isAtMost(HINGE.left.toFloat())
        assertThat(favorites.left).isAtLeast(HINGE.right.toFloat())
        assertThat(favorites.top).isEqualTo(latest.top)
        assertThat(composeRule.onNodeWithText("Latest 1").bounds().right).isAtMost(HINGE.left.toFloat())
        assertThat(composeRule.onNodeWithText("Favorite 1").bounds().left).isAtLeast(HINGE.right.toFloat())
    }

    @Test
    fun `the search box on the page stays left of the hinge`() {
        showPage(bookWindow())

        assertThat(searchBox().right).isAtMost(HINGE.left.toFloat() - MARGIN)
    }

    @Test
    fun `sideways, the search box in the top row stays left of the hinge and the actions right of it`() {
        show { HomeTopBar(searchField = rememberTextFieldState(), windowLayout = bookWindow(isLandscape = true)) }

        assertThat(searchBox().right).isAtMost(HINGE.left.toFloat() - MARGIN)
        val settings = composeRule.onNodeWithTag(HomeScreenTestTags.SETTINGS_BUTTON).bounds()
        assertThat(settings.left).isAtLeast(HINGE.right.toFloat())
    }

    @Test
    fun `a hinge that leaves no room beside it changes nothing`() {
        showPage(bookWindow(hinge = IntRect(left = 40, top = 0, right = 60, bottom = 900)))

        val latest = header(R.string.latest_comics_section_title)
        val favorites = header(R.string.favorite_comics_section_title)
        assertThat(favorites.left).isEqualTo(latest.left)
        assertThat(favorites.top).isGreaterThan(latest.bottom)
    }

    @Test
    fun `what the list says in place of its comics stays left of the hinge`() {
        var listState by mutableStateOf(HomeListState.EMPTY_LIBRARY)
        show {
            ComicsContent(state = content(comics = emptyList(), listState = listState), windowLayout = bookWindow())
        }
        assertLeftOfHinge(composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE))

        listState = HomeListState.LOADING
        assertLeftOfHinge(composeRule.onNodeWithTag(HomeScreenTestTags.LOADING))

        listState = HomeListState.LOAD_ERROR
        assertLeftOfHinge(composeRule.onNodeWithTag(HomeScreenTestTags.LOAD_ERROR))

        listState = HomeListState.NO_RESULTS
        assertLeftOfHinge(composeRule.onNodeWithText(context.getString(R.string.home_widgets_no_results_title)))
    }

    @Test
    fun `the scan strip stays left of the hinge`() {
        show { ScanBanner(uiState = HomeUIState(isScanningFolders = true), onIntent = null, windowLayout = bookWindow()) }

        assertLeftOfHinge(composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_BANNER))
    }

    private fun assertLeftOfHinge(node: SemanticsNodeInteraction) {
        composeRule.waitForIdle()
        assertThat(node.bounds().right).isAtMost(HINGE.left.toFloat())
    }

    private fun bookWindow(isLandscape: Boolean = false, hinge: IntRect = HINGE) =
        WindowLayout(WidthClass.MEDIUM, HeightClass.EXPANDED, isLandscape, Fold.Book(hinge))

    private fun header(title: Int): Rect = composeRule.onNodeWithText(context.getString(title)).bounds()

    private fun searchBox(): Rect = composeRule.onNode(hasSetTextAction()).bounds()

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot

    private fun showPage(windowLayout: WindowLayout) = show {
        ComicsContent(state = content(comics = comics("Latest"), listState = HomeListState.LOADING), windowLayout = windowLayout)
    }

    /** The page's state, with [comics] on the Latest shelf and as many on the Favorites one. */
    @Composable
    private fun content(comics: List<Comic>, listState: HomeListState) = HomeContentState(
        uiState = HomeUIState(),
        comics = pagingItems(emptyList()),
        latestComics = pagingItems(comics),
        favoriteComics = pagingItems(if (comics.isEmpty()) comics else comics("Favorite")),
        listState = listState,
    )

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent { ComiquetaThemeContent { content() } }
        composeRule.waitForIdle()
    }

    @Composable
    private fun pagingItems(comics: List<Comic>): LazyPagingItems<Comic> =
        remember { MutableStateFlow(PagingData.from(comics)) }.collectAsLazyPagingItems()

    private fun comics(kind: String) = List(5) { index ->
        Comic(filePath = "content://comics/$kind-$index.cbz", title = "$kind ${index + 1}")
    }

    private companion object {
        /** Off the middle and with a width, so that halving the window would not pass. */
        val HINGE = IntRect(left = 380, top = 0, right = 400, bottom = 900)
        const val MARGIN = 24
    }
}
