package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.rememberPageCurlState
import kotlinx.coroutines.CancellationException

private const val TAG = "ZoomablePage"

/**
 * One item of the paged reader - a page, or two pages to a spread - with its pinch-zoom and pan (KI-01 and
 * KI-02 in `conductor/knowledge/`). The arithmetic lives in [PageTransform]; this reads the pointer events and
 * keeps the state.
 *
 * - Only the current item handles gestures. One that stops being current drops back to fit; one that becomes current
 *   again is restored at the zoom the view model kept, so the zoom survives a page turn.
 * - While the item is current, every change to its transform goes to [onTransformChange], for the view model to keep.
 * - [onGestureOwnershipChange] says when the handler takes the fingers and when it lets them go. The screen locks the
 *   page curl's navigation for as long as it owns them, without waiting for the scale to round-trip through the view
 *   model, so a pan never turns the page.
 *
 * @param pageIndex the item's index in the page curl: a page, or a spread in double-page mode.
 */
@Composable
internal fun ZoomablePage(
    uiState: ViewerUIState,
    pageIndex: Int,
    pageCurlState: PageCurlState,
    onTransformChange: (PageTransform) -> Unit,
    onGestureOwnershipChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryPage = if (uiState.isDoublePageMode) pageIndex * 2 else pageIndex
    val secondaryPage = if (uiState.isDoublePageMode) primaryPage + 1 else -1

    var transform by remember(pageIndex) { mutableStateOf(PageTransform()) }
    // Set once this item, current, has taken the view model's zoom; until then its own transform is not reported.
    var hasRestored by remember(pageIndex) { mutableStateOf(false) }

    LaunchedEffect(pageCurlState.current) {
        if (pageIndex == pageCurlState.current) {
            if (uiState.zoomScale > ZOOMED_IN_SCALE) {
                transform = PageTransform(uiState.zoomScale, uiState.zoomOffsetX, uiState.zoomOffsetY)
            }
            hasRestored = true
        } else {
            if (transform.scale > MIN_PAGE_SCALE) {
                transform = PageTransform()
            }
            hasRestored = false
        }
    }

    LaunchedEffect(transform, hasRestored) {
        if (pageIndex == pageCurlState.current && hasRestored) {
            onTransformChange(transform)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val primaryBitmap: ImageBitmap? = uiState.loadedPages[primaryPage]
        val secondaryBitmap: ImageBitmap? =
            if (secondaryPage in 0 until uiState.pageCount) uiState.loadedPages[secondaryPage] else null
        val isLoading = uiState.isLoadingPage.contains(primaryPage) ||
            (secondaryPage != -1 && uiState.isLoadingPage.contains(secondaryPage))

        val zoomPanModifier = Modifier
            .fillMaxSize()
            .pointerInput(pageIndex, (primaryBitmap != null), pageCurlState.current) {
                if (pageIndex != pageCurlState.current) {
                    if (transform.scale > MIN_PAGE_SCALE) {
                        transform = PageTransform()
                    }
                    return@pointerInput
                }
                val bitmap = primaryBitmap ?: return@pointerInput
                val viewport = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
                val contentAspectRatio = spreadAspectRatio(bitmap.width, bitmap.height, secondaryBitmap?.width)

                awaitPointerEventScope {
                    var owningGesture = false
                    // The loop only ever ends by throwing: cancellation when the page or its keys change, or an
                    // unexpected failure. Either way the navigation lock is released here. `kotlin.runCatching`, not
                    // the receiver overload this scope would pick, which moves the awaits off the restricted scope.
                    kotlin.runCatching {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val changes = event.changes
                            if (changes.isEmpty()) {
                                continue
                            }
                            val pressedCount = changes.count { it.pressed }

                            if (pressedCount == 0) {
                                // Gesture finished: a residual or NaN-corrupted zoom drops back to fit, and the
                                // navigation lock is released.
                                transform = transform.settled()
                                if (owningGesture) {
                                    owningGesture = false
                                    onGestureOwnershipChange(false)
                                    changes.forEach { it.consume() }
                                }
                                continue
                            }

                            if (!transform.handlesFrame(pressedCount, owningGesture)) {
                                continue
                            }
                            if (!owningGesture) {
                                owningGesture = true
                                onGestureOwnershipChange(true)
                            }

                            transform = transform.afterFrame(
                                pressedCount = pressedCount,
                                zoom = event.calculateZoom(),
                                pan = event.calculatePan(),
                                centroid = event.calculateCentroid(useCurrent = true),
                                viewport = viewport,
                                contentAspectRatio = contentAspectRatio,
                            )

                            // Consume everything handled, so the page curl detector cancels instead of reading
                            // this as a swipe.
                            changes.forEach { it.consume() }
                        }
                    }.onFailure { e ->
                        if (owningGesture) {
                            owningGesture = false
                            onGestureOwnershipChange(false)
                        }
                        if (e is CancellationException) throw e
                        TimberLogger.logE(
                            TAG,
                            "[Comiqueta][ZoomablePage] gesture handler stopped on page=$pageIndex",
                            e
                        )
                    }
                }
            }
            .graphicsLayer {
                scaleX = transform.scale
                scaleY = transform.scale
                translationX = transform.offsetX
                translationY = transform.offsetY
            }

        if (primaryBitmap != null) {
            Row(
                modifier = if (pageIndex == pageCurlState.current) {
                    zoomPanModifier
                        .align(Alignment.Center)
                        .background(ComiquetaTheme.colorScheme.surfaceVariant)
                } else {
                    Modifier
                        .align(Alignment.Center)
                        .background(ComiquetaTheme.colorScheme.surfaceVariant)
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    bitmap = primaryBitmap,
                    contentDescription = stringResource(R.string.comic_page_description, primaryPage + 1),
                    contentScale = ContentScale.Fit,
                    modifier = if (secondaryBitmap != null) Modifier.weight(1f) else Modifier
                )
                if (secondaryBitmap != null) {
                    Image(
                        bitmap = secondaryBitmap,
                        contentDescription = stringResource(R.string.comic_page_description, secondaryPage + 1),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(ComiquetaTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text(
                        stringResource(R.string.comic_page_description, primaryPage + 1),
                        color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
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
            onTransformChange = {},
            onGestureOwnershipChange = {}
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
