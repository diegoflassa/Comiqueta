package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "ZoomablePage"

/**
 * What a reader item says about its zoom.
 *
 * @param onTransformChange every change to the current item's transform, for the view model to keep.
 * @param onGestureOwnershipChange true when the handler takes the fingers, false when it lets them go. The screen locks
 *   the page curl's navigation for as long as it owns them, without waiting for the scale to round-trip through the
 *   view model, so a pan never turns the page.
 * @param onRetry try a page that could not be shown again.
 */
internal data class PageCallbacks(
    val onTransformChange: (PageTransform) -> Unit,
    val onGestureOwnershipChange: (Boolean) -> Unit,
    val onRetry: (Int) -> Unit = {},
)

/** One item's zoom: the transform on screen, and whether it has taken over the view model's zoom yet. */
@Stable
internal class PageZoomState(val pageIndex: Int) {
    var transform by mutableStateOf(PageTransform())

    /** Set once this item, current, has taken the view model's zoom; until then its own transform is not reported. */
    var hasRestored by mutableStateOf(false)

    fun dropToFit() {
        if (transform.scale > MIN_PAGE_SCALE) {
            transform = PageTransform()
        }
    }
}

/**
 * The zoom of the item at [pageIndex]. It drops back to fit when the item stops being current and takes the view
 * model's zoom when it becomes current again.
 */
@Composable
internal fun rememberPageZoomState(
    uiState: ViewerUIState,
    pageIndex: Int,
    pageCurlState: PageCurlState,
    onTransformChange: (PageTransform) -> Unit,
): PageZoomState {
    val zoom = remember(pageIndex) { PageZoomState(pageIndex) }

    LaunchedEffect(pageCurlState.current) {
        if (pageIndex == pageCurlState.current) {
            if (uiState.zoomScale > ZOOMED_IN_SCALE) {
                zoom.transform = PageTransform(uiState.zoomScale, uiState.zoomOffsetX, uiState.zoomOffsetY)
            }
            zoom.hasRestored = true
        } else {
            zoom.dropToFit()
            zoom.hasRestored = false
        }
    }

    LaunchedEffect(zoom.transform, zoom.hasRestored) {
        if (pageIndex == pageCurlState.current && zoom.hasRestored) {
            onTransformChange(zoom.transform)
        }
    }
    return zoom
}

/**
 * One pointer-input session of a page's pinch-zoom and pan: it takes the fingers when a frame is its to handle, moves
 * [zoom], and lets them go when the last one lifts or the session ends. The arithmetic lives in [PageTransform].
 */
internal class PageZoomGesture(
    private val zoom: PageZoomState,
    private val viewport: Size,
    private val contentAspectRatio: Float,
    private val onOwnershipChange: (Boolean) -> Unit,
) {
    private var isOwningGesture = false

    val pageIndex: Int get() = zoom.pageIndex

    fun onPointerEvent(event: PointerEvent) {
        if (event.changes.isEmpty()) return
        val pressedCount = event.changes.count { it.pressed }
        when {
            pressedCount == 0 -> finish(event.changes)
            zoom.transform.handlesFrame(pressedCount, isOwningGesture) -> handle(event, pressedCount)
        }
    }

    /** Gives the fingers back, if they are held. */
    fun release() {
        if (isOwningGesture) {
            isOwningGesture = false
            onOwnershipChange(false)
        }
    }

    // Gesture finished: a residual or NaN-corrupted zoom drops back to fit, and the navigation lock is released.
    private fun finish(changes: List<PointerInputChange>) {
        zoom.transform = zoom.transform.settled()
        if (isOwningGesture) {
            release()
            changes.forEach { it.consume() }
        }
    }

    private fun handle(event: PointerEvent, pressedCount: Int) {
        if (!isOwningGesture) {
            isOwningGesture = true
            onOwnershipChange(true)
        }
        zoom.transform = zoom.transform.afterFrame(
            pressedCount = pressedCount,
            zoom = event.calculateZoom(),
            pan = event.calculatePan(),
            centroid = event.calculateCentroid(useCurrent = true),
            viewport = viewport,
            contentAspectRatio = contentAspectRatio,
        )
        // Consume everything handled, so the page curl detector cancels instead of reading this as a swipe.
        event.changes.forEach { it.consume() }
    }
}

/** Feeds [gesture] the pointer's events until the page or its keys change. */
internal suspend fun PointerInputScope.readPageZoom(gesture: PageZoomGesture) {
    awaitPointerEventScope {
        // The loop only ever ends by throwing: cancellation when the page or its keys change, or an unexpected
        // failure. Either way the navigation lock is released here. `kotlin.runCatching`, not the receiver overload
        // this scope would pick, which moves the awaits off the restricted scope.
        kotlin.runCatching {
            while (true) {
                gesture.onPointerEvent(awaitPointerEvent(PointerEventPass.Main))
            }
        }.onFailure { e ->
            gesture.release()
            if (e is CancellationException) throw e
            TimberLogger.logE(TAG, "[Comiqueta][ZoomablePage] gesture handler stopped on page=${gesture.pageIndex}", e)
        }
    }
}
