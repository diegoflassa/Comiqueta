package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.rememberPageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.pagesOfSpread
import dev.diegoflassa.comiqueta.viewer.ui.sheetColor

/**
 * One item of the paged reader - a page, or two pages to a spread - with its pinch-zoom and pan (KI-01 and
 * KI-02 in `conductor/knowledge/`). The arithmetic lives in [PageTransform]; `PageZoom.kt` reads the pointer events and
 * keeps the state.
 *
 * - Only the current item handles gestures. One that stops being current drops back to fit; one that becomes current
 *   again is restored at the zoom the view model kept, so the zoom survives a page turn.
 * - While the item is current, every change to its transform and to who holds the fingers goes to [callbacks].
 *
 * @param pageIndex the item's index in the page curl: a page, or a spread in double-page mode.
 */
@Composable
internal fun ZoomablePage(
    uiState: ViewerUIState,
    pageIndex: Int,
    pageCurlState: PageCurlState,
    callbacks: PageCallbacks,
    modifier: Modifier = Modifier,
) {
    val pages = if (uiState.isDoublePageMode) pagesOfSpread(pageIndex, uiState.pageCount) else listOf(pageIndex)
    // One page lies across the fold; two keep off it
    val hinge = (LocalWindowLayout.current.fold as? Fold.Book)?.hinge.takeIf { uiState.isDoublePageMode }

    val zoom = rememberPageZoomState(uiState, pageIndex, pageCurlState, callbacks.onTransformChange)

    // Every page is an opaque sheet, so that a turn covers the page below: the reader's black round the artwork, or the
    // colour of the page's own border where the reader asked for it
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(uiState.sheetColor(pages))
    ) {
        // Zoom goes by whichever half has art; with none it stays off
        val art: List<ImageBitmap> = pages.mapNotNull { uiState.loadedPages[it] }

        val zoomPanModifier = Modifier
            .fillMaxSize()
            .pointerInput(pageIndex, art.size, pageCurlState.current, hinge) {
                if (pageIndex != pageCurlState.current) {
                    zoom.dropToFit()
                    return@pointerInput
                }
                val bitmap = art.firstOrNull() ?: return@pointerInput
                // A half with no art takes its room all the same, as wide as the one that has
                val otherWidth = if (pages.size > 1 || hinge != null) art.last().width else null
                val viewport = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
                readPageZoom(
                    PageZoomGesture(
                        zoom = zoom,
                        viewport = viewport,
                        contentAspectRatio = ratioAcrossGap(
                            pagesRatio = spreadAspectRatio(bitmap.width, bitmap.height, otherWidth),
                            gap = hinge?.width?.toFloat() ?: 0f,
                            viewport = viewport
                        ),
                        onOwnershipChange = callbacks.onGestureOwnershipChange,
                    )
                )
            }
            .graphicsLayer {
                scaleX = zoom.transform.scale
                scaleY = zoom.transform.scale
                translationX = zoom.transform.offsetX
                translationY = zoom.transform.offsetY
            }

        val isBeingRead = pageIndex == pageCurlState.current
        PageRow(
            uiState = uiState,
            pages = pages,
            modifier = if (isBeingRead && art.isNotEmpty()) zoomPanModifier else Modifier,
            hinge = hinge,
            onRetry = callbacks.onRetry.takeIf { isBeingRead },
        )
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
    readingMode = ReadingMode.DOUBLE,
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
            callbacks = PageCallbacks(onTransformChange = {}, onGestureOwnershipChange = {})
        )
    }
}

@Preview(name = "ZoomablePage · Idle · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Idle · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ZoomablePage · Idle · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ZoomablePageIdlePreview() {
    ZoomablePagePreviewContent(previewStateIdle)
}

@Preview(name = "ZoomablePage · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ZoomablePage · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ZoomablePage · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ZoomablePageLoadingPreview() {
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

@Preview(name = "ZoomablePage · Matched edges · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Composable
private fun ZoomablePageMatchedEdgesPreview() {
    ZoomablePagePreviewContent(
        previewStatePage().copy(isEdgeMatchingEnabled = true, pageEdgeColors = mapOf(0 to ReaderColors.comicPagePaper))
    )
}

// endregion
