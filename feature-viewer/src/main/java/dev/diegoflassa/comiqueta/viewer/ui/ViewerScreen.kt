package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.viewer.ui.components.BackAction
import dev.diegoflassa.comiqueta.viewer.ui.components.LightSystemBarIcons
import dev.diegoflassa.comiqueta.viewer.ui.components.ViewerBody
import dev.diegoflassa.comiqueta.viewer.ui.components.ViewerBottomBar
import dev.diegoflassa.comiqueta.viewer.ui.components.ViewerTopBar
import dev.diegoflassa.comiqueta.viewer.ui.components.ZOOMED_IN_SCALE
import dev.diegoflassa.comiqueta.viewer.ui.components.rememberEdgeGestureExclusion
import java.util.UUID

@Composable
fun ViewerScreen(
    modifier: Modifier = Modifier,
    comicPath: Uri? = null,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    viewerViewModel: ViewerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val viewerUIState: ViewerUIState by viewerViewModel.uiState.collectAsStateWithLifecycle()

    // Two viewers overlap while one fades out and another opens, and they share the view model: each says which it is
    val screenId = remember { UUID.randomUUID().toString() }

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

    LaunchedEffect(key1 = Unit) {
        viewerViewModel.effect.collect { effect ->
            when (effect) {
                is ViewerEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }

                is ViewerEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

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
        onIntent = { intent -> viewerViewModel.reduce(intent) }
    )
}

@Composable
internal fun ViewerScreenContent(
    uiState: ViewerUIState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onIntent: ((ViewerIntent) -> Unit)? = null
) {
    // The top bar's arrow and the system back fire one action, so they share one guard (UI_RULES §19.6): two back
    // presses inside the window would pop two screens. The handler itself stays enabled - disabled, the press would
    // fall through to the activity and close the app - and the guard drops the second press instead.
    val backGuard = rememberBounceGuard("[Comiqueta][Viewer] Back")
    BackHandler { backGuard.run { onBack() } }

    // The reader is black in both themes.
    LightSystemBarIcons()

    // Set for as long as the page gesture handler owns the touches - a pinch, or a
    // single-finger pan while zoomed in. It is local so the lock takes effect on the very
    // first event, without waiting for the zoom scale to round-trip through the ViewModel.
    var isTransformGestureInProgress by remember { mutableStateOf(false) }
    // Zoom state is managed in the ViewModel for persistence; ZoomablePage restores a page from it.
    val isPageNavigationLocked = uiState.zoomScale > ZOOMED_IN_SCALE || isTransformGestureInProgress

    val excludeEdgeGestures = rememberEdgeGestureExclusion()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag(ViewerScreenTestTags.ROOT),
        containerColor = Color.Black, // Ensure black background for comic
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .onGloballyPositioned(excludeEdgeGestures),
            contentAlignment = Alignment.Center
        ) {
            ViewerBody(
                uiState = uiState,
                isNavigationLocked = isPageNavigationLocked,
                onIntent = onIntent,
                back = BackAction(isEnabled = !backGuard.isLocked, onClick = { backGuard.run { onBack() } }),
                onGestureOwnershipChange = { isTransformGestureInProgress = it }
            )

            ViewerTopBar(
                uiState = uiState,
                isBackEnabled = !backGuard.isLocked,
                onBackClick = { backGuard.run { onBack() } },
                onIntent = onIntent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            )

            ViewerBottomBar(
                uiState = uiState,
                onIntent = onIntent,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }
}

// --- Previews ---

@androidx.compose.ui.tooling.preview.PreviewScreenSizes
@Composable
private fun ViewerScreenContentPreview() {
    dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent {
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

@androidx.compose.ui.tooling.preview.PreviewScreenSizes
@androidx.compose.ui.tooling.preview.Preview(
    name = "Viewer - Dark - Immersive",
    group = "Viewer",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ViewerScreenContentImmersivePreview() {
    dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent {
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

@androidx.compose.ui.tooling.preview.PreviewScreenSizes
@Composable
private fun ViewerScreenContentLoadingPreview() {
    dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                isLoadingPage = setOf(0),
                pageCount = 0
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.PreviewScreenSizes
@Composable
private fun ViewerScreenContentErrorPreview() {
    dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent {
        ViewerScreenContent(
            onBack = {},
            uiState = ViewerUIState(
                openError = "This comic could not be opened. Check that its file is still on the device or card.",
                isUiVisible = true
            )
        )
    }
}
