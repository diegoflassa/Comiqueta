package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.ui.widgets.LoadingState
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeListState
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

private val LoadingAreaHeight = 240.dp

/** Under the category tabs: what the list has to say, or its comics. */
internal fun LazyGridScope.allComicsSection(state: HomeContentState, section: ComicSectionState, page: ComicPage) {
    when (state.listState) {
        HomeListState.LOAD_ERROR -> message("load_error", page) {
            LoadErrorContent(onRetry = { page.onIntent(HomeIntent.RetryLoadComics) })
        }

        HomeListState.EMPTY_LIBRARY, HomeListState.EMPTY_TAB -> message("empty", page) {
            EmptyStateContent(
                modifier = Modifier.testTag(HomeScreenTestTags.EMPTY_STATE),
                tab = state.uiState.currentBottomNavItem,
                addFolderInFlight = state.uiState.isAddFolderInFlight,
                onIntent = page.onIntent
            )
        }

        HomeListState.LOADING, HomeListState.NO_RESULTS, HomeListState.CONTENT -> {
            insideMargins("all_header") { AllComicsHeader(state.uiState, section, page) }
            if (section.isExpanded) comicsUnderHeader(state, page)
        }
    }
}

/** "All comics", a tab's own comics, or the results of a search or a category. */
@Composable
private fun AllComicsHeader(uiState: HomeUIState, section: ComicSectionState, page: ComicPage) {
    SectionHeader(
        title = if (uiState.isFiltered) {
            uiState.chosenCategory?.name ?: stringResource(R.string.results_section_title)
        } else {
            stringResource(uiState.currentBottomNavItem.listTitle)
        },
        isExpanded = section.isExpanded,
        onHeaderClick = { section.isExpanded = !section.isExpanded },
        viewModes = ViewModeChoice(uiState.viewMode) { page.onIntent(HomeIntent.ViewModeChanged(it)) }
    )
}

private fun LazyGridScope.comicsUnderHeader(state: HomeContentState, page: ComicPage) {
    when {
        state.listState == HomeListState.LOADING -> message("loading", page) {
            LoadingState(
                modifier = Modifier
                    .height(LoadingAreaHeight)
                    .testTag(HomeScreenTestTags.LOADING)
            )
        }

        state.listState == HomeListState.NO_RESULTS -> message("no_results", page) {
            NoResultsContent(
                isSearch = state.uiState.searchQuery.isNotBlank(),
                onShowAllCategories = { page.onIntent(HomeIntent.CategorySelected(null)) },
                onClearSearch = { page.onIntent(HomeIntent.ClearSearch) }
            )
        }

        else -> comics(state.comics, state.uiState.viewMode, page)
    }
}

/** The comics themselves, keyed by their files so the page keeps its place while the library changes under it. */
private fun LazyGridScope.comics(comics: LazyPagingItems<Comic>, viewMode: ViewMode, page: ComicPage) {
    items(
        count = comics.itemCount,
        key = comics.itemKey { it.filePath },
        contentType = comics.itemContentType { viewMode }
    ) { index ->
        when (viewMode) {
            ViewMode.LIST -> ComicListItem(comic = comics[index], enabled = page.isEnabled, onIntent = page.onIntent)
            ViewMode.GRID -> ComicCoverItem(comic = comics[index], enabled = page.isEnabled, onIntent = page.onIntent)
        }
    }
}

@get:StringRes
private val BottomNavItems.listTitle: Int
    get() = when (this) {
        BottomNavItems.HOME -> R.string.all_comics_section_title
        BottomNavItems.READ -> R.string.bottom_nav_read
        BottomNavItems.NEW -> R.string.bottom_nav_new
        BottomNavItems.FAVORITES -> R.string.bottom_nav_favorites
    }

/** What the list says in place of its comics. In a window folded like a book it keeps left of the hinge. */
private fun LazyGridScope.message(key: String, page: ComicPage, content: @Composable () -> Unit) {
    acrossPage(key, page) {
        Box(modifier = Modifier.endingBefore(page.fold, margin = 0.dp)) { content() }
    }
}
