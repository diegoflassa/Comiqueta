package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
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
                index = index,
                bitmap = uiState.loadedThumbnails[index] ?: uiState.loadedPages[index],
                isSelected = uiState.currentPage == index,
                isLoading = uiState.isLoadingThumbnail.contains(index),
                onClick = { onPageSelected(index) },
                onLoadRequest = { onLoadThumbnail(index) }
            )
        }
    }
}

@Composable
fun ThumbnailItem(
    index: Int,
    bitmap: ImageBitmap?,
    isSelected: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    onLoadRequest: () -> Unit
) {
    LaunchedEffect(Unit) {
        if (bitmap == null && !isLoading) {
            onLoadRequest()
        }
    }

    Box(
        modifier = Modifier
            .width(60.dp.scaled())
            .fillMaxHeight()
            .clip(RoundedCornerShape(ComiquetaTheme.dimen.paddingExtraSmall.scaled()))
            .background(ComiquetaTheme.colorScheme.surfaceVariant)
            .border(
                width = if (isSelected) 2.dp.scaled() else 0.dp,
                color = if (isSelected) ComiquetaTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(ComiquetaTheme.dimen.paddingExtraSmall.scaled())
            )
            // §19 exempt: a thumbnail goes to its page, so a second tap lands where the first did, and a tap on
            // another thumbnail is a new choice the reader made.
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(ComiquetaTheme.dimen.bottomAppBarIconSize.scaled()),
                strokeWidth = 2.dp.scaled()
            )
        } else {
            Text(
                text = (index + 1).toString(),
                style = ComiquetaTheme.typography.typography.labelSmall,
                color = ComiquetaTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// region Previews

private const val PREVIEW_PAGE_COUNT = 24

// Functions, not vals: a bitmap held by a top-level val would be allocated whenever this file's class loads.
private fun previewStateLoading() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    isLoadingThumbnail = setOf(0, 1, 2, 3)
)

private fun previewStateLoaded() = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT,
    currentPage = 2,
    loadedThumbnails = (0 until 4).associateWith { ImageBitmap(120, 180) }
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
