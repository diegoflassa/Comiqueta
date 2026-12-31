package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.core.R as CoreR

/** A page's artwork, as large as its room lets it be, on white paper for a page drawn on a transparent background. */
@Composable
internal fun PageArtwork(bitmap: ImageBitmap, pageNumber: Int, modifier: Modifier = Modifier) {
    Image(
        bitmap = bitmap,
        contentDescription = stringResource(R.string.comic_page_description, pageNumber),
        contentScale = ContentScale.Fit,
        // As wide and as tall as the artwork: two pages side by side meet, and the paper shows only under it
        modifier = modifier
            .aspectRatio(bitmap.width.toFloat() / bitmap.height)
            .background(ReaderColors.comicPagePaper)
    )
}

/**
 * A page whose artwork is not there: the spinner while it loads, that it could not be shown if it failed, otherwise its
 * number. [onRetry] is null on a page that is not the one being read, which then has no button: it lies over the page in
 * hand, and would take its taps.
 */
@Composable
internal fun PagePlaceholder(page: PageState, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Box(
        modifier.background(ReaderColors.viewerPlaceholder),
        contentAlignment = Alignment.Center
    ) {
        when {
            page.isLoading -> CircularProgressIndicator(color = ReaderColors.onViewerPlaceholder)
            page.hasFailed -> PageFailed(onRetry)
            else -> Text(
                stringResource(R.string.comic_page_description, page.number),
                color = ReaderColors.onViewerPlaceholder
            )
        }
    }
}

/** What a placeholder says about its page; [number] counts from 1. */
internal data class PageState(val number: Int, val isLoading: Boolean = false, val hasFailed: Boolean = false)

/** What [uiState] says about the page at [index]. */
internal fun pageState(uiState: ViewerUIState, index: Int) = PageState(
    number = index + 1,
    isLoading = index in uiState.isLoadingPage,
    hasFailed = index in uiState.failedPages
)

@Composable
private fun PageFailed(onRetry: (() -> Unit)?) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.viewer_components_page_failed),
            color = ReaderColors.onViewerPlaceholder,
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            // §19 exempt: the first tap takes the page out of the failed ones, so a second finds nothing to retry
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReaderColors.viewerBarText,
                    contentColor = ReaderColors.viewerBackdrop
                ),
                modifier = Modifier.testTag(ViewerScreenTestTags.PAGE_RETRY_BUTTON)
            ) {
                Text(stringResource(CoreR.string.common_retry))
            }
        }
    }
}

/**
 * The pages of one item of the paged reader: one in the middle, or two that meet there. In a window folded like a book
 * they meet at its [hinge] and keep off it, and the page left over at the end of an odd comic stands on its left. A page
 * without its artwork says why in its own half; [onRetry] is null unless this is the item being read.
 */
@Composable
internal fun PageRow(
    uiState: ViewerUIState,
    pages: List<Int>,
    modifier: Modifier = Modifier,
    hinge: IntRect? = null,
    onRetry: ((Int) -> Unit)? = null
) {
    val isInHalves = pages.size > 1 || hinge != null
    val density = LocalDensity.current
    Row(modifier = modifier.fillMaxSize()) {
        PageRoom(
            uiState = uiState,
            index = pages.first(),
            towards = if (isInHalves) Alignment.CenterEnd else Alignment.Center,
            modifier = if (hinge == null) Modifier.weight(1f) else Modifier.width(with(density) { hinge.left.toDp() }),
            onRetry = onRetry
        )
        if (hinge != null) Spacer(Modifier.width(with(density) { hinge.width.toDp() }))
        if (pages.size > 1) {
            PageRoom(uiState, pages[1], towards = Alignment.CenterStart, modifier = Modifier.weight(1f), onRetry = onRetry)
        } else if (hinge != null) {
            Spacer(Modifier.weight(1f))
        }
    }
}

/** The room one page has. Its artwork stands [towards] the page beside it. */
@Composable
private fun PageRoom(uiState: ViewerUIState, index: Int, towards: Alignment, modifier: Modifier, onRetry: ((Int) -> Unit)?) {
    Box(modifier = modifier.fillMaxHeight(), contentAlignment = towards) {
        val bitmap = uiState.loadedPages[index]
        if (bitmap != null) {
            PageArtwork(bitmap = bitmap, pageNumber = index + 1)
        } else {
            PagePlaceholder(
                page = pageState(uiState, index),
                modifier = Modifier.fillMaxSize(),
                onRetry = onRetry?.let { retry -> { retry(index) } }
            )
        }
    }
}

// region Previews
@Preview(name = "PageRow · One half failed · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PageRow · One half failed · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PageRowPreview() {
    ComiquetaThemeContent {
        PageRow(
            uiState = ViewerUIState(pageCount = 2, failedPages = setOf(0), isLoadingPage = setOf(1)),
            pages = listOf(0, 1),
            onRetry = {}
        )
    }
}
// endregion
