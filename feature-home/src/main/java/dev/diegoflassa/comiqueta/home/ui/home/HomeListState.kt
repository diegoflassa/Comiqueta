package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import kotlinx.coroutines.delay

/** Long enough for the library's usual answer to a new filter, so that the list does not blink on every letter typed. */
private const val PREVIOUS_COMICS_STAY_MILLIS = 300L

/** What stands under the category tabs. */
internal enum class HomeListState {
    LOADING,
    LOAD_ERROR,
    EMPTY_LIBRARY,
    EMPTY_TAB,
    NO_RESULTS,
    CONTENT,
}

/** What the list says, from the page source's answer. Comics already there stay, whatever a refresh comes to. */
internal fun homeListState(refresh: LoadState, itemCount: Int, uiState: HomeUIState): HomeListState = when {
    itemCount > 0 -> HomeListState.CONTENT
    refresh is LoadState.Loading -> HomeListState.LOADING
    refresh is LoadState.Error -> HomeListState.LOAD_ERROR
    uiState.isFiltered -> HomeListState.NO_RESULTS
    uiState.currentBottomNavItem != BottomNavItems.HOME -> HomeListState.EMPTY_TAB
    else -> HomeListState.EMPTY_LIBRARY
}

/** The last list that had an answer, and what the answer was. */
private data class AnsweredList(val comics: LazyPagingItems<Comic>, val state: HomeListState)

/**
 * What Home shows while [pages] are read. An answer counts only for the filter that asked for it; until it comes the
 * list is loading, with two exceptions that keep it still: the comics of the filter before stay for a moment, and an
 * empty list that is read again, as it is for every comic a scan saves, keeps its message.
 */
@Composable
internal fun rememberHomeContentState(
    uiState: HomeUIState,
    pages: ComicsPages,
    latestComics: LazyPagingItems<Comic>,
    favoriteComics: LazyPagingItems<Comic>,
): HomeContentState {
    val comics = pages.flow.collectAsLazyPagingItems()
    var answered by remember { mutableStateOf<AnsweredList?>(null) }
    var isLate by remember(pages, uiState.comicsQuery) { mutableStateOf(false) }
    LaunchedEffect(pages, uiState.comicsQuery) {
        delay(PREVIOUS_COMICS_STAY_MILLIS)
        isLate = true
    }

    // The filter and its pages reach the screen one after the other
    val isAsked = pages.query == uiState.comicsQuery
    val listState = if (isAsked) {
        homeListState(comics.loadState.refresh, comics.itemCount, uiState)
    } else {
        HomeListState.LOADING
    }
    SideEffect { if (listState != HomeListState.LOADING) answered = AnsweredList(comics, listState) }

    val kept = answered?.takeIf { last ->
        listState == HomeListState.LOADING && when (last.state) {
            HomeListState.CONTENT -> !isLate
            HomeListState.LOADING, HomeListState.LOAD_ERROR -> false
            HomeListState.EMPTY_LIBRARY, HomeListState.EMPTY_TAB, HomeListState.NO_RESULTS -> isAsked && last.comics === comics
        }
    }
    return HomeContentState(
        uiState = uiState,
        comics = kept?.comics ?: comics,
        latestComics = latestComics,
        favoriteComics = favoriteComics,
        listState = kept?.state ?: listState
    )
}
