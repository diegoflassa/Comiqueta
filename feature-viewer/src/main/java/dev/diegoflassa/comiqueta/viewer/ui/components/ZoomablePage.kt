package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.rememberPageCurlState

/**
 * One item of the paged reader - a page, or two pages to a spread - with its pinch-zoom and pan (KI-01 and
 * KI-02 in `conductor/knowledge/`). The arithmetic lives in [PageTransform]; `PageZoom.kt` reads the pointer events and
 * keeps the state.
 *
 * - Only the current item handles gestures. One that stops being current drops back to fit; one that becomes current
 *   again is restored at the zoom the view model kept, so the zoom survives a page turn.
 * - While the item is current, every change to its transform and to who holds the fingers goes to [zoomCallbacks].
 *
 * @param pageIndex the item's index in the page curl: a page, or a spread in double-page mode.
 */
@Composable
internal fun ZoomablePage(
    uiState: ViewerUIState,
    pageIndex: Int,
    pageCurlState: PageCurlState,
    zoomCallbacks: PageZoomCallbacks,
    modifier: Modifier = Modifier,
) {
    val primaryPage = if (uiState.isDoublePageMode) pageIndex * 2 else pageIndex
    val secondaryPage = if (uiState.isDoublePageMode) primaryPage + 1 else -1

    val zoom = rememberPageZoomState(uiState, pageIndex, pageCurlState, zoomCallbacks.onTransformChange)

    // Every page is an opaque sheet in the reader's black: black round the artwork, and a turn covers the page below
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ReaderColors.viewerBackdrop)
    ) {
        val primaryBitmap: ImageBitmap? = uiState.loadedPages[primaryPage]
        val secondaryBitmap: ImageBitmap? =
            if (secondaryPage in 0 until uiState.pageCount) uiState.loadedPages[secondaryPage] else null

        val zoomPanModifier = Modifier
            .fillMaxSize()
            .pointerInput(pageIndex, (primaryBitmap != null), pageCurlState.current) {
                if (pageIndex != pageCurlState.current) {
                    zoom.dropToFit()
                    return@pointerInput
                }
                val bitmap = primaryBitmap ?: return@pointerInput
                readPageZoom(
                    PageZoomGesture(
                        zoom = zoom,
                        viewport = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()),
                        contentAspectRatio = spreadAspectRatio(bitmap.width, bitmap.height, secondaryBitmap?.width),
                        onOwnershipChange = zoomCallbacks.onGestureOwnershipChange,
                    )
                )
            }
            .graphicsLayer {
                scaleX = zoom.transform.scale
                scaleY = zoom.transform.scale
                translationX = zoom.transform.offsetX
                translationY = zoom.transform.offsetY
            }

        if (primaryBitmap != null) {
            val artworkModifier = if (pageIndex == pageCurlState.current) zoomPanModifier else Modifier
            PageArtwork(
                primary = primaryBitmap,
                secondary = secondaryBitmap,
                pageNumber = primaryPage + 1,
                modifier = artworkModifier.align(Alignment.Center),
            )
        } else {
            PagePlaceholder(
                isLoading = uiState.isLoadingPage.contains(primaryPage) ||
                    (secondaryPage != -1 && uiState.isLoadingPage.contains(secondaryPage)),
                pageNumber = primaryPage + 1,
            )
        }
    }
}

// region Previews

private const val PREVIEW_PAGE_COUNT = 24
private const val PREVIEW_PAGE_WIDTH_PX = 1000
private const val PREVIEW_PAGE_HEIGHT_PX = 1500

private val previewStateIdle = ViewerUIState(
    comicTitle = "Saga, Vol. 1",
    pageCount = PREVIEW_PAGE_COUNT
)

private val previewStateLoading = previewStateIdle.copy(isLoadingPage = setOf(0))

// Functions, not vals: a bitmap held by a top-level val would be allocated whenever this file's class loads.
private fun previewStatePage() = previewStateIdle.copy(
    loadedPages = mapOf(0 to ImageBitmap(PREVIEW_PAGE_WIDTH_PX, PREVIEW_PAGE_HEIGHT_PX))
)

private fun previewStateSpread() = previewStateIdle.copy(
    isDoublePageMode = true,
    loadedPages = mapOf(
        0 to ImageBitmap(PREVIEW_PAGE_WIDTH_PX, PREVIEW_PAGE_HEIGHT_PX),
        1 to ImageBitmap(PREVIEW_PAGE_WIDTH_PX, PREVIEW_PAGE_HEIGHT_PX)
    )
)

@Composable
private fun ZoomablePagePreviewContent(uiState: ViewerUIState) {
    ComiquetaThemeContent {
        ZoomablePage(
            uiState = uiState,
            pageIndex = 0,
            pageCurlState = rememberPageCurlState(initialCurrent = 0),
            zoomCallbacks = PageZoomCallbacks(onTransformChange = {}, onGestureOwnershipChange = {})
        )
    }
}

@Preview(name = "ZoomablePage · Idle · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Idle · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ZoomablePageIdlePreview() {
    ZoomablePagePreviewContent(previewStateIdle)
}

@Preview(name = "ZoomablePage · Idle · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ZoomablePageIdleDarkPreview() {
    ZoomablePagePreviewContent(previewStateIdle)
}

@Preview(name = "ZoomablePage · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ZoomablePageLoadingPreview() {
    ZoomablePagePreviewContent(previewStateLoading)
}

@Preview(name = "ZoomablePage · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ZoomablePageLoadingDarkPreview() {
    ZoomablePagePreviewContent(previewStateLoading)
}

@Preview(name = "ZoomablePage · Page · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Page · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ZoomablePagePagePreview() {
    ZoomablePagePreviewContent(previewStatePage())
}

@Preview(name = "ZoomablePage · Spread · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Spread · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ZoomablePageSpreadPreview() {
    ZoomablePagePreviewContent(previewStateSpread())
}

// endregion
