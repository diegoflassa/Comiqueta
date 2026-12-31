package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState

// The parts ViewerScreen lays out: the pages under their top bar, what stands at their foot, and, on a half-open
// window, what stands below the fold.

/** Keeps the screen on while there is a comic to read and the reader is in view. */
@Composable
internal fun Modifier.keptOnWhileReading(uiState: ViewerUIState): Modifier {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isReading = uiState.pageCount > 0 && uiState.openError == null &&
        lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    return if (isReading) keepScreenOn() else this
}

/** The pages, or why there are none, with the top bar over them. */
@Composable
internal fun BoxScope.ReaderPages(uiState: ViewerUIState, onIntent: ((ViewerIntent) -> Unit)?, back: BackAction) {
    // Set for as long as the page gesture handler owns the touches - a pinch, or a
    // single-finger pan while zoomed in. It is local so the lock takes effect on the very
    // first event, without waiting for the zoom scale to round-trip through the ViewModel.
    var isTransformGestureInProgress by remember { mutableStateOf(false) }

    ViewerBody(
        uiState = uiState,
        // Zoom state is managed in the ViewModel for persistence; ZoomablePage restores a page from it.
        isNavigationLocked = uiState.zoomScale > ZOOMED_IN_SCALE || isTransformGestureInProgress,
        onIntent = onIntent,
        back = back,
        onGestureOwnershipChange = { isTransformGestureInProgress = it }
    )

    ViewerTopBar(
        uiState = uiState,
        isBackEnabled = back.isEnabled,
        onBackClick = back.onClick,
        onIntent = onIntent,
        modifier = Modifier.align(Alignment.TopCenter)
    )
}

/** The foot of the page: the reader's messages over its bottom bar. */
@Composable
internal fun ReaderFoot(
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val isBarShown = uiState.isUiVisible && uiState.pageCount > 0
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // With no bar under it, the message keeps clear of the navigation bar itself
        ReaderSnackbarHost(
            state = snackbarHostState,
            modifier = if (isBarShown) Modifier else Modifier.navigationBarsPadding()
        )
        ViewerBottomBar(
            uiState = uiState,
            onIntent = onIntent,
            isInOneRow = LocalWindowLayout.current.heightClass == HeightClass.COMPACT
        )
    }
}

/** The part below a level hinge: the messages and the controls, which stay whether or not the bars show. */
@Composable
internal fun BelowTheFold(
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ReaderSnackbarHost(snackbarHostState)
        if (uiState.pageCount > 0) {
            ViewerControls(uiState = uiState, onIntent = onIntent, isInOneRow = false)
        }
    }
}

/** The reader's messages, in its own colours. */
@Composable
private fun ReaderSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = state, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = ReaderColors.viewerBarSurface.copy(alpha = 1f),
            contentColor = ReaderColors.viewerBarText
        )
    }
}

// region Previews
@Preview(name = "ReaderFoot · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", backgroundColor = 0xFF000000)
@Preview(name = "ReaderFoot · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240", backgroundColor = 0xFF000000)
@Composable
private fun ReaderFootPreview() {
    ComiquetaThemeContent {
        ReaderFoot(
            uiState = ViewerUIState(comicTitle = "Saga, Vol. 1", pageCount = 10, currentPage = 2),
            onIntent = null,
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
// endregion
