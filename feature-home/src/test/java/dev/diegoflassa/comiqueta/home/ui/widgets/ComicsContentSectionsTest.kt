package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The two shelves belong to Home itself. They used to stand above the list on every tab and over a search too, so what
 * the tab or the search had found started below the fold, under a title that said "All Comics".
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h1600dp-xhdpi")
class ComicsContentSectionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `Home shows both shelves above all comics`() {
        show(HomeUIState())

        assertShown(R.string.latest_comics_section_title)
        assertShown(R.string.favorite_comics_section_title)
        assertShown(R.string.all_comics_section_title)
    }

    @Test
    fun `the Read tab shows only its own list, under its name`() = assertOnlyTheTab(BottomNavItems.READ, R.string.bottom_nav_read)

    @Test
    fun `the New tab shows only its own list, under its name`() = assertOnlyTheTab(BottomNavItems.NEW, R.string.bottom_nav_new)

    @Test
    fun `the Favorites tab shows only its own list, under its name`() =
        assertOnlyTheTab(BottomNavItems.FAVORITES, R.string.bottom_nav_favorites)

    @Test
    fun `a search shows its results without the shelves`() {
        show(HomeUIState(searchQuery = "Akira"))

        assertNoShelves()
        assertShown(R.string.results_section_title)
    }

    /** The category tabs stand under the shelves: without them a tap on a tab would move the tabs away from the finger. */
    @Test
    fun `a chosen category keeps the shelves`() {
        show(HomeUIState(selectedCategory = Category(2, "Manga", 0)))

        assertShown(R.string.latest_comics_section_title)
        assertShown(R.string.favorite_comics_section_title)
        composeRule.onNodeWithText("Manga").assertIsDisplayed()
    }

    private fun assertOnlyTheTab(tab: BottomNavItems, @StringRes title: Int) {
        show(HomeUIState(currentBottomNavItem = tab))

        assertNoShelves()
        composeRule.onNodeWithText(context.getString(R.string.all_comics_section_title)).assertDoesNotExist()
        assertShown(title)
    }

    private fun assertNoShelves() {
        composeRule.onNodeWithText(context.getString(R.string.latest_comics_section_title)).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.favorite_comics_section_title)).assertDoesNotExist()
    }

    private fun assertShown(@StringRes text: Int) {
        composeRule.onNodeWithText(context.getString(text)).assertIsDisplayed()
    }

    private fun show(uiState: HomeUIState) {
        composeRule.setContent {
            val comics = remember {
                MutableStateFlow(PagingData.from(listOf(Comic(filePath = "content://comics/1.cbz", title = "Comic 1"))))
            }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(state = HomeContentState(uiState, comics, comics, comics), onIntent = {})
            }
        }
        composeRule.waitForIdle()
    }
}
