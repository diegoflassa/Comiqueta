package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.preview.previewArt
import dev.diegoflassa.comiqueta.core.ui.sound.PageTurnSound
import dev.diegoflassa.comiqueta.core.ui.sound.rememberPageTurnSound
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

// Where across the page a tap stops turning back, and where it starts turning forward; between them it is a centre tap.
// Measured from the side the comic is read from
private const val BACKWARD_TAP_UNTIL = 0.3f
private const val FORWARD_TAP_FROM = 0.7f

/**
 * The comic a page, or a spread, at a time, turned with a page curl.
 *
 * The curl and its gestures are made for a comic read from left to right. For one read from right to left the whole curl is
 * mirrored, and each page in it is mirrored back: the page lifts from its left edge, a tap or a drag that went back goes
 * forward, and what is on the page is as it was.
 */
@Composable
internal fun CurlPages(
    uiState: ViewerUIState,
    isNavigationLocked: Boolean,
    onIntent: ((ViewerIntent) -> Unit)?,
    onGestureOwnershipChange: (Boolean) -> Unit,
    turnSound: PageTurnSound = rememberPageTurnSound(uiState.isPageFlipSoundEnabled)
) {
    val displayPageCount = uiState.displayPageCount
    val displayPageIndex = uiState.displayPageIndex
    // Created on the page, or the spread, the reader is on, and then moved only by the two effects below (KI-08).
    // ViewerBody keeps one of these per comic, per layout and per direction.
    val pageCurlState = rememberPageCurlState(initialCurrent = displayPageIndex)

    KeepCurlOnReaderPage(pageCurlState, uiState, onIntent, turnSound)

    val pageCurlConfig = rememberViewerCurlConfig(isNavigationLocked) {
        onIntent?.invoke(ViewerIntent.ToggleUiVisibility)
    }

    val mirror = if (uiState.readingDirection == ReadingDirection.RIGHT_TO_LEFT) {
        Modifier.graphicsLayer { scaleX = -1f }
    } else {
        Modifier
    }

    PageFlip(
        modifier = Modifier.fillMaxSize().then(mirror),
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
            ),
            modifier = mirror
        )
    }
}

/**
 * Moves the curl when the reader's page changes, and the reader's page when the curl is turned. Only a turn sounds: a
 * jump moves the curl to where the reader already is.
 */
@Composable
private fun KeepCurlOnReaderPage(
    pageCurlState: PageCurlState,
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?,
    turnSound: PageTurnSound
) {
    val displayPageIndex = uiState.displayPageIndex

    LaunchedEffect(displayPageIndex) {
        if (pageCurlState.current != displayPageIndex && displayPageIndex < uiState.displayPageCount) {
            pageCurlState.current = displayPageIndex
        }
    }

    LaunchedEffect(pageCurlState.current) {
        // Compared as spreads: the reader may be on the second page of one, and it is on screen all the same
        if (pageCurlState.current != displayPageIndex) {
            if (uiState.isPageFlipSoundEnabled) turnSound.play(uiState.pageFlipSoundVolume)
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

@Composable
private fun CurlPagesRightToLeftPreviewContent(mode: ReadingMode) {
    ComiquetaThemeContent {
        CurlPages(
            uiState = ViewerUIState(
                comicTitle = "Saga, Vol. 1",
                pageCount = 10,
                currentPage = 2,
                readingMode = mode,
                chosenDirection = ReadingDirection.RIGHT_TO_LEFT,
                loadedPages = (0 until 6).associateWith { previewArt(it) }
            ),
            isNavigationLocked = false,
            onIntent = null,
            onGestureOwnershipChange = {}
        )
    }
}

@Preview(name = "CurlPages · RightToLeft · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CurlPages · RightToLeft · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CurlPagesRightToLeftPreview() {
    CurlPagesRightToLeftPreviewContent(ReadingMode.SINGLE)
}

@Preview(name = "CurlPages · RightToLeftTwoPages · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CurlPages · RightToLeftTwoPages · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CurlPagesRightToLeftTwoPagesPreview() {
    CurlPagesRightToLeftPreviewContent(ReadingMode.DOUBLE)
}
// endregion
