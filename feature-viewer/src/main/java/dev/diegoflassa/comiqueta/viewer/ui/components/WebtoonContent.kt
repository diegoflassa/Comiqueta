package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import kotlinx.coroutines.flow.filterNotNull

private const val TAG = "WebtoonContent"

// What an item of the list was laid out with: the end of the list only counts once its pages have their real height
private const val PAGE_IMAGE = "page"
private const val PAGE_PLACEHOLDER = "placeholder"

/** What the reader has in view: the page at the top, and the comic's last page once it is on screen with its image. */
private data class WebtoonPosition(val topPage: Int, val shownLastPage: Int?)

private fun LazyListState.webtoonPosition(): WebtoonPosition {
    val visible = layoutInfo.visibleItemsInfo
    // canScrollForward is also false before the first layout, hence the empty check
    val isEndShown = visible.isNotEmpty() && !canScrollForward && visible.all { it.contentType == PAGE_IMAGE }
    return WebtoonPosition(firstVisibleItemIndex, visible.lastOrNull()?.index.takeIf { isEndShown })
}

@Composable
fun WebtoonContent(
    uiState: ViewerUIState,
    onPageSelected: (page: Int, byTurningThePage: Boolean) -> Unit,
    onPagesOnScreen: (IntRange) -> Unit,
    onToggleUi: () -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = uiState.currentPage)
    // The scroll collector outlives recompositions, so it has to read the latest page and callback
    val currentPage by rememberUpdatedState(uiState.currentPage)
    val currentOnPageSelected by rememberUpdatedState(onPageSelected)
    val currentOnPagesOnScreen by rememberUpdatedState(onPagesOnScreen)

    LaunchedEffect(uiState.currentPage) {
        if (listState.firstVisibleItemIndex != uiState.currentPage) {
            listState.scrollToItem(uiState.currentPage)
        }
    }

    // Near the end a jump is clamped while the pages are placeholders, and their images can push the page off screen
    val isCurrentPageLoaded = uiState.loadedPages[uiState.currentPage] != null
    LaunchedEffect(isCurrentPageLoaded) {
        if (isCurrentPageLoaded && !listState.isScrollInProgress && listState.firstVisibleItemIndex < uiState.currentPage) {
            listState.scrollToItem(uiState.currentPage)
        }
    }

    // A page that moves by itself - the list put back, or a page above arriving - is not one the reader turned
    var isScrolledByReader by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { if (it is DragInteraction.Start) isScrolledByReader = true }
    }

    // Several pages can be on screen, so the viewer is told all of them to decode
    LaunchedEffect(listState) {
        snapshotFlow {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) null else visible.first().index..visible.last().index
        }.filterNotNull().collect { currentOnPagesOnScreen(it) }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.webtoonPosition() }.collect { (topPage, shownLastPage) ->
            val page = when {
                // The last page may be too short to ever reach the top, so the end of the list stands for it
                shownLastPage != null -> shownLastPage
                // Nor can the list bring the page the viewer is on to the top from here: it is still on screen
                !listState.canScrollForward -> maxOf(topPage, currentPage)
                else -> topPage
            }
            if (page != currentPage) {
                if (page == shownLastPage) TimberLogger.logD(TAG, "[Comiqueta][Viewer] webtoon end of list: reporting page index=$page")
                currentOnPageSelected(page, isScrolledByReader)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            // §19 exempt: each tap shows or hides the bars; a guard would drop a quick hide the reader meant.
            .clickable { onToggleUi() }
    ) {
        items(
            count = uiState.pageCount,
            contentType = { index -> if (uiState.loadedPages[index] != null) PAGE_IMAGE else PAGE_PLACEHOLDER }
        ) { index ->
            WebtoonPageItem(
                index = index,
                bitmap = uiState.loadedPages[index],
                isLoading = uiState.isLoadingPage.contains(index)
            )
        }
    }
}

@Composable
fun WebtoonPageItem(
    index: Int,
    bitmap: ImageBitmap?,
    isLoading: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ComiquetaTheme.dimen.paddingExtraSmall.scaled())
            .heightIn(min = 200.dp.scaled()),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.comic_page_description, index + 1),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(400.dp.scaled())
                    .background(ReaderColors.viewerPlaceholder),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = ReaderColors.onViewerPlaceholder)
                } else {
                    Text(
                        stringResource(R.string.comic_page_description, index + 1),
                        color = ReaderColors.onViewerPlaceholder
                    )
                }
            }
        }
    }
}

// region Previews

private const val PREVIEW_PAGE_COUNT = 24
private const val PREVIEW_PAGES_IN_HAND = 4
private const val PREVIEW_PAGE_WIDTH = 1000
private const val PREVIEW_PAGE_HEIGHT = 1500

// Functions, not vals: a bitmap held by a top-level val would be allocated whenever this file's class loads.
private fun previewStateLoading() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    isLoadingPage = (0 until PREVIEW_PAGES_IN_HAND).toSet()
)

private fun previewStateLoaded() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    loadedPages = (0 until PREVIEW_PAGES_IN_HAND).associateWith { ImageBitmap(PREVIEW_PAGE_WIDTH, PREVIEW_PAGE_HEIGHT) }
)

@Preview(name = "WebtoonContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "WebtoonContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun WebtoonContentLoadingPreview() {
    ComiquetaThemeContent {
        WebtoonContent(uiState = previewStateLoading(), onPageSelected = { _, _ -> }, onPagesOnScreen = {}, onToggleUi = {})
    }
}

@Preview(name = "WebtoonContent · Pages · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "WebtoonContent · Pages · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun WebtoonContentPagesPreview() {
    ComiquetaThemeContent {
        WebtoonContent(uiState = previewStateLoaded(), onPageSelected = { _, _ -> }, onPagesOnScreen = {}, onToggleUi = {})
    }
}

// endregion
