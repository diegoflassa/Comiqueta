package dev.diegoflassa.comiqueta.home.ui.home

import androidx.paging.compose.LazyPagingItems
import dev.diegoflassa.comiqueta.core.domain.model.Comic

/** What the home screen shows: its state, the three paged lists, and what the first of them has to say. */
internal data class HomeContentState(
    val uiState: HomeUIState,
    val comics: LazyPagingItems<Comic>,
    val latestComics: LazyPagingItems<Comic>,
    val favoriteComics: LazyPagingItems<Comic>,
    val listState: HomeListState = homeListState(comics.loadState.refresh, comics.itemCount, uiState)
)
