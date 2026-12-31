package dev.diegoflassa.comiqueta.home.ui.home

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.home.domain.usecase.PaginatedComicsParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * What one filter of the list asked for, and what the library has answered to it. Every filter has pages of its own, so
 * a late answer to an older one can neither show under the new filter nor end its loading.
 */
class ComicsPages(val query: PaginatedComicsParams) {

    private val _flow = MutableStateFlow(comicsWith(LoadState.Loading))

    /** A StateFlow, so that a screen that comes back has its comics, and its place among them, from the first frame. */
    val flow: StateFlow<PagingData<Comic>> = _flow.asStateFlow()

    fun show(comics: PagingData<Comic>) {
        _flow.value = comics
    }

    companion object {
        /** What a query that could not even start leaves in the list. */
        fun failed(error: Throwable): PagingData<Comic> = comicsWith(LoadState.Error(error))

        /**
         * No comics, and why. A plain `PagingData.empty()` in a StateFlow counts as an answer already given: read as
         * one, it said that the library was empty before the library had been asked.
         */
        private fun comicsWith(refresh: LoadState): PagingData<Comic> {
            val idle = LoadState.NotLoading(endOfPaginationReached = false)
            return PagingData.empty(LoadStates(refresh = refresh, prepend = idle, append = idle))
        }
    }
}
