package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Activity
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.components.BackAction
import dev.diegoflassa.comiqueta.viewer.ui.components.LightSystemBarIcons
import dev.diegoflassa.comiqueta.viewer.ui.components.BelowTheFold
import dev.diegoflassa.comiqueta.viewer.ui.components.ReaderFoot
import dev.diegoflassa.comiqueta.viewer.ui.components.ReaderPages
import dev.diegoflassa.comiqueta.viewer.ui.components.keptOnWhileReading
import dev.diegoflassa.comiqueta.viewer.ui.components.rememberEdgeGestureExclusion
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun ViewerScreen(
    modifier: Modifier = Modifier,
    comicPath: Uri? = null,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    viewerViewModel: ViewerViewModel = hiltViewModel(),
    readingModeViewModel: ReadingModeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val viewerUIState: ViewerUIState by viewerViewModel.uiState.collectAsStateWithLifecycle()

    // Two viewers overlap while one fades out and another opens, and they share the view model: each says which it is
    val screenId = remember { UUID.randomUUID().toString() }

    // Before the comic, so that it opens in the layout it stays in
    val hasRoomForTwoPages = LocalWindowLayout.current.hasRoomForTwoPages
    LaunchedEffect(viewerViewModel, hasRoomForTwoPages) {
        viewerViewModel.reduce(ViewerIntent.WindowChanged(hasRoomForTwoPages))
    }

    LaunchedEffect(comicPath) {
        if (comicPath != null) {
            viewerViewModel.reduce(ViewerIntent.LoadComic(comicPath.toString(), screenId))
        }
    }

    DisposableEffect(viewerViewModel) {
        onDispose {
            viewerViewModel.reduce(ViewerIntent.ViewerClosed)
            // The view model outlives this screen (it is the Activity's), so nothing else says the comic was left. After a
            // rotation the same comic is drawn again at once, and copying it again would be the wait this avoids.
            if (activity?.isChangingConfigurations != true) viewerViewModel.reduce(ViewerIntent.ReleaseComic(screenId))
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewerViewModel.reduce(ViewerIntent.InBackground(false)) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) viewerViewModel.reduce(ViewerIntent.InBackground(true))
    }

    val snackbarHostState = remember { SnackbarHostState() }
    ReaderMessages(viewerViewModel, readingModeViewModel, snackbarHostState)

    // Smart Reading Mode: Handle Immersive Mode
    DisposableEffect(viewerUIState.isUiVisible) {
        val activity = context as? Activity
        val window = activity?.window
        if (window != null) {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            if (!viewerUIState.isUiVisible) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            // Restore bars when leaving the screen or if needed
            activity?.window?.let { win ->
                WindowInsetsControllerCompat(win, win.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    ViewerScreenContent(
        uiState = viewerUIState,
        onBack = { navigationViewModel?.goBack() },
        modifier = modifier,
        onIntent = { intent ->
            if (intent is ViewerIntent.ChooseReadingMode) readingModeViewModel.choose(intent.mode) else viewerViewModel.reduce(intent)
        },
        snackbarHostState = snackbarHostState
    )
}

/** What the view models have to say. Each message is shown on the side, so that the next is not kept waiting. */
@Composable
private fun ReaderMessages(
    viewerViewModel: ViewerViewModel,
    readingModeViewModel: ReadingModeViewModel,
    snackbarHostState: SnackbarHostState
) {
    LaunchedEffect(viewerViewModel) {
        viewerViewModel.effect.collect { effect ->
            val message = when (effect) {
                is ViewerEffect.ShowError -> effect.message
                is ViewerEffect.ShowMessage -> effect.message
            }
            launch { snackbarHostState.showSnackbar(message) }
        }
    }
    val modeNotSaved = stringResource(R.string.viewer_error_reading_mode_not_saved)
    LaunchedEffect(readingModeViewModel) {
        readingModeViewModel.saveFailed.collect { launch { snackbarHostState.showSnackbar(modeNotSaved) } }
    }
}

@Composable
internal fun ViewerScreenContent(
    uiState: ViewerUIState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onIntent: ((ViewerIntent) -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    // The top bar's arrow and the system back fire one action, so they share one guard (UI_RULES §19.6): two back
    // presses inside the window would pop two screens. The handler itself stays enabled - disabled, the press would
    // fall through to the activity and close the app - and the guard drops the second press instead.
    val backGuard = rememberBounceGuard("[Comiqueta][Viewer] Back")
    BackHandler { backGuard.run { onBack() } }

    // The reader is black in both themes.
    LightSystemBarIcons()

    val excludeEdgeGestures = rememberEdgeGestureExclusion()
    // Half open with the hinge across: the page above it, the controls always shown below
    val tabletop = LocalWindowLayout.current.fold as? Fold.Tabletop
    val density = LocalDensity.current

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag(ViewerScreenTestTags.ROOT)
            .keptOnWhileReading(uiState),
        containerColor = ReaderColors.viewerBackdrop,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (tabletop == null) {
                            Modifier.weight(1f)
                        } else {
                            Modifier.height(with(density) { tabletop.hinge.top.toDp() })
                        }
                    )
                    .testTag(ViewerScreenTestTags.PAGE_AREA)
                    .onGloballyPositioned(excludeEdgeGestures),
                contentAlignment = Alignment.Center
            ) {
                ReaderPages(
                    uiState = uiState,
                    onIntent = onIntent,
                    back = BackAction(isEnabled = !backGuard.isLocked, onClick = { backGuard.run { onBack() } })
                )

                if (tabletop == null) {
                    ReaderFoot(uiState, onIntent, snackbarHostState, Modifier.align(Alignment.BottomCenter))
                }
            }

            if (tabletop != null) {
                BelowTheFold(
                    uiState = uiState,
                    onIntent = onIntent,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = with(density) { tabletop.hinge.height.toDp() })
                )
            }
        }
    }
}

// region Previews

@Preview(name = "ViewerScreenContent · Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerScreenContent · Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerScreenContentPreview() {
    ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                comicTitle = "Sample Comic",
                pageCount = 10,
                currentPage = 2,
                isUiVisible = true
            )
        )
    }
}

@Preview(name = "ViewerScreenContent · Immersive · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerScreenContent · Immersive · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ViewerScreenContent · Immersive · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ViewerScreenContentImmersivePreview() {
    ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                comicTitle = "Sample Comic",
                pageCount = 10,
                currentPage = 5,
                isUiVisible = false
            )
        )
    }
}

@Preview(name = "ViewerScreenContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerScreenContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                isLoadingPage = setOf(0),
                pageCount = 0
            )
        )
    }
}

@Preview(name = "ViewerScreenContent · Error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerScreenContent · Error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerScreenContentErrorPreview() {
    ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                openError = "This comic could not be opened. Check that its file is still on the device or card.",
                isUiVisible = true
            )
        )
    }
}
// endregion
