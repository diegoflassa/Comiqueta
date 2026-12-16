package dev.diegoflassa.comiqueta.home.ui.home

import androidx.paging.compose.LazyPagingItems
import dev.diegoflassa.comiqueta.core.domain.model.Comic

/** What the home screen shows: its state, and the three paged lists. */
internal data class HomeContentState(
    val uiState: HomeUIState,
    val comics: LazyPagingItems<Comic>,
    val latestComics: LazyPagingItems<Comic>,
    val favoriteComics: LazyPagingItems<Comic>
)
