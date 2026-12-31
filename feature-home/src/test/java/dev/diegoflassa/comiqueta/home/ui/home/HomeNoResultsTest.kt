package dev.diegoflassa.comiqueta.home.ui.home

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What Home says when the category, the tab and the search leave nothing to list, and the way out it offers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class HomeNoResultsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `a category with nothing in the open tab says so, and leads back to all categories`() {
        show(FAVORITES.copy(selectedCategory = MANGA))

        composeRule.onNodeWithText(context.getString(R.string.home_widgets_empty_category)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.home_widgets_all_categories)).performClick()

        assertThat(intents).containsExactly(HomeIntent.CategorySelected(null))
    }

    @Test
    fun `a search that finds nothing inside a category speaks of the search`() {
        show(FAVORITES.copy(selectedCategory = MANGA, searchQuery = "Akira"))

        composeRule.onNodeWithText(context.getString(R.string.no_comics_found_for_search)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.home_widgets_all_categories)).assertDoesNotExist()
    }

    @Test
    fun `a search that finds nothing offers to clear it`() {
        show(HomeUIState(searchQuery = "Akira"))

        composeRule.onNodeWithText(context.getString(R.string.home_widgets_clear_search)).performClick()

        assertThat(intents).containsExactly(HomeIntent.ClearSearch)
    }

    /** "All" was taken for a category of its own: tapping it over an empty library blamed a filter nobody had set. */
    @Test
    fun `the All category filters nothing, so an empty library still invites to add a folder`() {
        show(HomeUIState(selectedCategory = ALL))

        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.no_comics_found_for_search)).assertDoesNotExist()
    }

    @Test
    fun `under All, the list keeps the open tab's name`() {
        show(FAVORITES.copy(selectedCategory = ALL), comics = listOf(Comic(filePath = "content://comics/1.cbz", title = "Akira")))

        composeRule.onNodeWithText(Category.ALL_NAME).assertDoesNotExist()
    }

    private fun show(uiState: HomeUIState, comics: List<Comic> = emptyList()) {
        composeRule.setContent {
            val page = rememberPreviewLazyPagingItems(comics)
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            ComiquetaThemeContent {
                HomeScreenContent(
                    state = HomeContentState(uiState, page, none, none),
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = { intents += it }
                )
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        val ALL = Category(id = Category.ALL_ID, name = Category.ALL_NAME, createdAt = 0L)
        val MANGA = Category(id = 7L, name = "Manga", createdAt = 1_000L)
        val FAVORITES = HomeUIState(currentBottomNavItem = BottomNavItems.FAVORITES, flags = setOf(ComicFlags.FAVORITE))
    }
}
