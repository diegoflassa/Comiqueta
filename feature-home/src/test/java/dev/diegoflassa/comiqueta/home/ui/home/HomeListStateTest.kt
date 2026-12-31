package dev.diegoflassa.comiqueta.home.ui.home

import androidx.paging.LoadState
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import org.junit.Test

/** What Home's list says for each answer of the page source, count of comics and filter. */
class HomeListStateTest {

    @Test
    fun `each answer has its own state`() {
        val cases = listOf(
            Case("the first page on its way", LOADING, 0, HOME, HomeListState.LOADING),
            Case("on its way in a tab", LOADING, 0, FAVORITES, HomeListState.LOADING),
            Case("on its way in a search", LOADING, 0, SEARCH, HomeListState.LOADING),
            Case("not read", FAILED, 0, HOME, HomeListState.LOAD_ERROR),
            Case("not read in a tab", FAILED, 0, FAVORITES, HomeListState.LOAD_ERROR),
            Case("nothing in the library", LOADED, 0, HOME, HomeListState.EMPTY_LIBRARY),
            Case("nothing under All", LOADED, 0, HOME.copy(selectedCategory = ALL), HomeListState.EMPTY_LIBRARY),
            Case("nothing in a tab", LOADED, 0, FAVORITES, HomeListState.EMPTY_TAB),
            Case("nothing in a tab under All", LOADED, 0, FAVORITES.copy(selectedCategory = ALL), HomeListState.EMPTY_TAB),
            Case("nothing in a category", LOADED, 0, HOME.copy(selectedCategory = MANGA), HomeListState.NO_RESULTS),
            Case("nothing in a tab's category", LOADED, 0, FAVORITES.copy(selectedCategory = MANGA), HomeListState.NO_RESULTS),
            Case("nothing found", LOADED, 0, SEARCH, HomeListState.NO_RESULTS),
            Case("comics", LOADED, 3, HOME, HomeListState.CONTENT),
            // Comics already there stay, whatever the refresh is doing or has come to
            Case("comics being read again", LOADING, 3, HOME, HomeListState.CONTENT),
            Case("comics not read again", FAILED, 3, HOME, HomeListState.CONTENT)
        )

        for (case in cases) {
            assertWithMessage(case.name)
                .that(homeListState(case.refresh, case.itemCount, case.uiState))
                .isEqualTo(case.expected)
        }
    }

    private class Case(
        val name: String,
        val refresh: LoadState,
        val itemCount: Int,
        val uiState: HomeUIState,
        val expected: HomeListState
    )

    private companion object {
        val LOADING = LoadState.Loading
        val FAILED = LoadState.Error(IllegalStateException("disk"))
        val LOADED = LoadState.NotLoading(endOfPaginationReached = false)

        val ALL = Category(id = Category.ALL_ID, name = Category.ALL_NAME, createdAt = 0L)
        val MANGA = Category(id = 7L, name = "Manga", createdAt = 0L)

        val HOME = HomeUIState()
        val FAVORITES = HomeUIState(currentBottomNavItem = BottomNavItems.FAVORITES)
        val SEARCH = HomeUIState(searchQuery = "Akira")
    }
}
