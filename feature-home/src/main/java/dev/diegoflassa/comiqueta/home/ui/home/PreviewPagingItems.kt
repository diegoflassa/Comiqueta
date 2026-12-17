package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Paged items over a plain list, for previews and tests. The flow holds its page from the start, so a preview, which
 * runs no effects, draws the items too.
 */
@Composable
fun <T : Any> rememberPreviewLazyPagingItems(items: List<T>): LazyPagingItems<T> =
    remember { MutableStateFlow(PagingData.from(items)) }.collectAsLazyPagingItems()
