package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState

@Composable
fun ThumbnailNavBar(
    modifier: Modifier = Modifier,
    uiState: ViewerUIState,
    onPageSelected: (Int) -> Unit,
    onLoadThumbnail: (Int) -> Unit
) {
    val scrollState = rememberLazyListState()

    // Auto-scroll to current page when it changes
    LaunchedEffect(uiState.currentPage) {
        if (uiState.pageCount > 0) {
            scrollState.animateScrollToItem(uiState.currentPage)
        }
    }

    LazyRow(
        state = scrollState,
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp.scaled()),
        contentPadding = PaddingValues(horizontal = ComiquetaTheme.dimen.paddingLarge.scaled()),
        horizontalArrangement = Arrangement.spacedBy(ComiquetaTheme.dimen.spacerSmall.scaled()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(uiState.pageCount) { index ->
            ThumbnailItem(
                thumbnail = Thumbnail(
                    index = index,
                    bitmap = uiState.loadedThumbnails[index] ?: uiState.loadedPages[index],
                    isSelected = uiState.currentPage == index,
                    isLoading = uiState.isLoadingThumbnail.contains(index)
                ),
                onClick = { onPageSelected(index) },
                onLoadRequest = { onLoadThumbnail(index) }
            )
        }
    }
}

/** What one cell of the bar shows. */
@Immutable
private data class Thumbnail(
    val index: Int,
    val bitmap: ImageBitmap?,
    val isSelected: Boolean,
    val isLoading: Boolean
)

@Composable
private fun ThumbnailItem(
    thumbnail: Thumbnail,
    onClick: () -> Unit,
    onLoadRequest: () -> Unit
) {
    val bitmap = thumbnail.bitmap
    val isSelected = thumbnail.isSelected
    // The cell is a button whatever it is showing: an image, a spinner or a number.
    val description = stringResource(R.string.viewer_components_thumbnail_page_desc, thumbnail.index + 1)

    // Asked for even when the page itself can stand in, which it does only while it stays near the one being read. It is
    // also how the thumbnails to keep are known: those near the last cell that came on screen.
    LaunchedEffect(Unit) { onLoadRequest() }

    Box(
        modifier = Modifier
            // Never narrower than a finger needs, however small the screen
            .width(maxOf(60.dp.scaled(), 48.dp))
            .fillMaxHeight()
            .clip(RoundedCornerShape(ComiquetaTheme.dimen.paddingExtraSmall.scaled()))
            .background(ReaderColors.viewerPlaceholder)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) ReaderColors.viewerThumbnailRing else Color.Transparent,
                shape = RoundedCornerShape(ComiquetaTheme.dimen.paddingExtraSmall.scaled())
            )
            // §19 exempt: a thumbnail goes to its page, so a second tap lands where the first did, and a tap on
            // another thumbnail is a new choice the reader made.
            .selectable(selected = isSelected, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (thumbnail.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(ComiquetaTheme.dimen.bottomAppBarIconSize.scaled()),
                strokeWidth = 2.dp.scaled(),
                color = ReaderColors.onViewerPlaceholder
            )
        } else {
            Text(
                text = (thumbnail.index + 1).toString(),
                style = ComiquetaTheme.typography.typography.labelSmall,
                color = ReaderColors.onViewerPlaceholder
            )
        }
    }
}

// region Previews

private const val PREVIEW_PAGE_COUNT = 24
private const val PREVIEW_BUSY_CELLS = 4
private const val PREVIEW_BITMAP_WIDTH = 120
private const val PREVIEW_BITMAP_HEIGHT = 180

// Functions, not vals: a bitmap held by a top-level val would be allocated whenever this file's class loads.
private fun previewStateLoading() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    isLoadingThumbnail = (0 until PREVIEW_BUSY_CELLS).toSet()
)

private fun previewStateLoaded() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    loadedThumbnails = (0 until PREVIEW_BUSY_CELLS).associateWith {
        ImageBitmap(PREVIEW_BITMAP_WIDTH, PREVIEW_BITMAP_HEIGHT)
    }
)

@Preview(name = "ThumbnailNavBar · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ThumbnailNavBar · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ThumbnailNavBarLoadingPreview() {
    ComiquetaThemeContent {
        ThumbnailNavBar(uiState = previewStateLoading(), onPageSelected = {}, onLoadThumbnail = {})
    }
}

@Preview(name = "ThumbnailNavBar · Thumbnails · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ThumbnailNavBar · Thumbnails · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ThumbnailNavBarThumbnailsPreview() {
    ComiquetaThemeContent {
        ThumbnailNavBar(uiState = previewStateLoaded(), onPageSelected = {}, onLoadThumbnail = {})
    }
}

// endregion
