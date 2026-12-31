package dev.diegoflassa.comiqueta.viewer.ui.components

import android.media.MediaPlayer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageFlip
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.PageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.rememberPageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.rememberPageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.firstPageOf
import dev.diegoflassa.comiqueta.viewer.ui.spreadCount
import dev.diegoflassa.comiqueta.viewer.ui.spreadOf

// Where across the page a tap stops turning back, and where it starts turning forward; between them it is a centre tap
private const val BACKWARD_TAP_UNTIL = 0.3f
private const val FORWARD_TAP_FROM = 0.7f

/** The comic a page, or a spread, at a time, turned with a page curl. */
@Composable
internal fun CurlPages(
    uiState: ViewerUIState,
    isNavigationLocked: Boolean,
    onIntent: ((ViewerIntent) -> Unit)?,
    onGestureOwnershipChange: (Boolean) -> Unit
) {
    val displayPageCount = uiState.displayPageCount
    val displayPageIndex = uiState.displayPageIndex
    // One curl state per comic and per page layout, created on the page the reader resumes at
    // and then moved only by the two effects below (KI-08). Keyed on the current page instead,
    // it was rebuilt on every turn, and in double-page mode it was seeded with a page index
    // where a spread index belongs, so the reader jumped pages on opening.
    val pageCurlState = rememberPageCurlState(
        uiState.comicPath,
        uiState.isDoublePageMode,
        initialCurrent = displayPageIndex
    )

    KeepCurlOnReaderPage(pageCurlState, uiState, onIntent)

    val pageCurlConfig = rememberViewerCurlConfig(isNavigationLocked) {
        onIntent?.invoke(ViewerIntent.ToggleUiVisibility)
    }

    PageFlip(
        modifier = Modifier.fillMaxSize(),
        count = displayPageCount,
        state = pageCurlState,
        config = pageCurlConfig,
    ) { pageIndexInCurl ->
        ZoomablePage(
            uiState = uiState,
            pageIndex = pageIndexInCurl,
            pageCurlState = pageCurlState,
            callbacks = PageCallbacks(
                onTransformChange = { transform ->
                    onIntent?.invoke(
                        ViewerIntent.UpdateZoom(transform.scale, transform.offsetX, transform.offsetY)
                    )
                },
                onGestureOwnershipChange = onGestureOwnershipChange,
                onRetry = { onIntent?.invoke(ViewerIntent.RetryPage(it)) }
            )
        )
    }
}

/** Moves the curl when the reader's page changes, and the reader's page when the curl is turned. */
@Composable
private fun KeepCurlOnReaderPage(
    pageCurlState: PageCurlState,
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?
) {
    // The page-flip sound is a placeholder until R.raw.page_flip exists, to be played by
    // MediaPlayer.create(context, R.raw.page_flip). Until then nothing plays.
    val mediaPlayer: MediaPlayer? = null
    val displayPageIndex = uiState.displayPageIndex

    LaunchedEffect(displayPageIndex) {
        if (pageCurlState.current != displayPageIndex && displayPageIndex < uiState.displayPageCount) {
            pageCurlState.current = displayPageIndex
            if (uiState.isPageFlipSoundEnabled) {
                mediaPlayer?.start()
            }
        }
    }

    LaunchedEffect(pageCurlState.current) {
        // Compared as spreads: the reader may be on the right-hand page, and it is on screen all the same
        if (pageCurlState.current != displayPageIndex) {
            val firstPage = if (uiState.isDoublePageMode) firstPageOf(pageCurlState.current) else pageCurlState.current
            onIntent?.invoke(ViewerIntent.GoToPage(firstPage, byTurningThePage = true))
        }
    }
}

/** What the curl counts and turns: spreads, or single pages. */
private val ViewerUIState.displayPageCount: Int get() = if (isDoublePageMode) spreadCount(pageCount) else pageCount

private val ViewerUIState.displayPageIndex: Int get() = if (isDoublePageMode) spreadOf(currentPage) else currentPage

@Composable
private fun rememberViewerCurlConfig(isNavigationLocked: Boolean, onToggleUi: () -> Unit): PageCurlConfig {
    val pageCurlConfig = rememberPageCurlConfig(
        dragForwardEnabled = true,
        dragBackwardEnabled = true,
        tapForwardEnabled = true,
        tapBackwardEnabled = true,
        dragThreshold = 0.1f, // 10% of screen width (allows micro-swipes)
        dragInteraction = PageCurlConfig.GestureDragInteraction(
            forward = PageCurlConfig.GestureDragInteraction.Config(target = androidx.compose.ui.geometry.Rect(0.0f, 0.0f, 1.0f, 1.0f)),
            backward = PageCurlConfig.GestureDragInteraction.Config(target = androidx.compose.ui.geometry.Rect(0.0f, 0.0f, 1.0f, 1.0f))
        ),
        // §19 exempt, both tap kinds: page turns accumulate - two taps are two pages the reader
        // asked for - and the centre tap shows or hides the bars each time it lands. A guard would
        // drop a turn or a quick hide the reader meant.
        tapInteraction = PageCurlConfig.TargetTapInteraction(
            forward = PageCurlConfig.TargetTapInteraction.Config(target = androidx.compose.ui.geometry.Rect(FORWARD_TAP_FROM, 0.0f, 1.0f, 1.0f)),
            backward = PageCurlConfig.TargetTapInteraction.Config(target = androidx.compose.ui.geometry.Rect(0.0f, 0.0f, BACKWARD_TAP_UNTIL, 1.0f))
        ),
        // Handle center taps (dead zone) for UI toggling
        onCustomTap = { size, offset ->
            val relativeX = offset.x / size.width
            if (relativeX > BACKWARD_TAP_UNTIL && relativeX < FORWARD_TAP_FROM) {
                onToggleUi()
                true
            } else {
                false
            }
        }
    )

    // Disable page navigation when zoomed to allow panning
    LaunchedEffect(isNavigationLocked) {
        val navigationEnabled = !isNavigationLocked
        pageCurlConfig.dragForwardEnabled = navigationEnabled
        pageCurlConfig.dragBackwardEnabled = navigationEnabled
        pageCurlConfig.tapForwardEnabled = navigationEnabled
        pageCurlConfig.tapBackwardEnabled = navigationEnabled
    }

    return pageCurlConfig
}

// region Previews
@Preview(name = "CurlPages · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CurlPages · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CurlPagesDefaultPreview() {
    ComiquetaThemeContent {
        CurlPages(
            uiState = ViewerUIState(comicTitle = "Saga, Vol. 1", pageCount = 10),
            isNavigationLocked = false,
            onIntent = null,
            onGestureOwnershipChange = {}
        )
    }
}
// endregion
