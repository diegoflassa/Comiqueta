package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Activity
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.R as CoreR
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.PageFlip
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.PageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.rememberPageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.rememberPageCurlState
import dev.diegoflassa.comiqueta.viewer.ui.components.ThumbnailNavBar
import dev.diegoflassa.comiqueta.viewer.ui.components.WebtoonContent
import dev.diegoflassa.comiqueta.viewer.ui.components.ZOOMED_IN_SCALE
import dev.diegoflassa.comiqueta.viewer.ui.components.ZoomablePage
import android.graphics.Rect as AndroidRect

private const val tag = "ViewerScreen"

@Composable
fun ViewerScreen(
    modifier: Modifier = Modifier,
    comicPath: Uri? = null,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    viewerViewModel: ViewerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val viewerUIState: ViewerUIState by viewerViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(comicPath) {
        if (comicPath != null) {
            viewerViewModel.reduce(ViewerIntent.LoadComic(comicPath.toString()))
        }
    }

    DisposableEffect(viewerViewModel) {
        onDispose { viewerViewModel.reduce(ViewerIntent.ViewerClosed) }
    }

    LaunchedEffect(key1 = Unit) {
        viewerViewModel.effect.collect { effect ->
            when (effect) {
                is ViewerEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    viewerViewModel.reduce(ViewerIntent.ErrorShown)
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
        modifier = modifier,
        navigationViewModel = navigationViewModel,
        uiState = viewerUIState,
        onIntent = { intent -> viewerViewModel.reduce(intent) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreenContent(
    modifier: Modifier = Modifier,
    navigationViewModel: NavigationViewModel? = null,
    uiState: ViewerUIState = ViewerUIState(),
    onIntent: ((ViewerIntent) -> Unit)? = null
) {
    // The top bar's arrow and the system back fire one action, so they share one guard (UI_RULES §19.6): two back
    // presses inside the window would pop two screens. The handler itself stays enabled - disabled, the press would
    // fall through to the activity and close the app - and the guard drops the second press instead.
    val backGuard = rememberBounceGuard("[Comiqueta][Viewer] Back")
    BackHandler { backGuard.run { navigationViewModel?.goBack() } }
    
    // Zoom state is managed in the ViewModel for persistence; ZoomablePage restores a page from it.
    val globalZoomScale = uiState.zoomScale
    
    // Set for as long as the page gesture handler owns the touches - a pinch, or a
    // single-finger pan while zoomed in. It is local so the lock takes effect on the very
    // first event, without waiting for the zoom scale to round-trip through the ViewModel.
    var isTransformGestureInProgress by remember { mutableStateOf(false) }
    val isPageNavigationLocked = globalZoomScale > ZOOMED_IN_SCALE || isTransformGestureInProgress

    val density = LocalDensity.current
    val view = LocalView.current
    var exclusionRects by retain { mutableStateOf<List<AndroidRect>>(emptyList()) }

    val exclusionWidthPx = with(density) { ComiquetaTheme.dimen.inputHeight.roundToPx() }
    val exclusionHeightPx = with(density) { (ComiquetaTheme.dimen.inputHeight * 5).roundToPx() }

    DisposableEffect(exclusionRects) {
        view.systemGestureExclusionRects = exclusionRects
        onDispose {
            view.systemGestureExclusionRects = emptyList()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Black, // Ensure black background for comic
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    val bounds = coordinates.boundsInWindow()

                    val centerY = (bounds.top + bounds.bottom) / 2
                    val halfHeight = (exclusionHeightPx / 2).toFloat()

                    val top = (centerY - halfHeight).coerceAtLeast(bounds.top).toInt()
                    val bottom = (centerY + halfHeight).coerceAtMost(bounds.bottom).toInt()

                    val leftStrip = AndroidRect(
                        bounds.left.toInt(),
                        top,
                        (bounds.left + exclusionWidthPx).toInt(),
                        bottom
                    )
                    val rightStrip = AndroidRect(
                        (bounds.right - exclusionWidthPx).toInt(),
                        top,
                        bounds.right.toInt(),
                        bottom
                    )
                    exclusionRects = listOf(leftStrip, rightStrip)
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.pageCount == 0 && (uiState.isLoadingPage.isNotEmpty() || uiState.comicPath != Uri.EMPTY) -> {
                    CircularProgressIndicator(color = Color.White)
                }

                uiState.error != null -> {
                    Text(
                        text = uiState.error,
                        color = ComiquetaTheme.colorScheme.error,
                        modifier = Modifier
                            .padding(ComiquetaTheme.dimen.paddingLarge.scaled())
                            // §19 exempt: clearing the error is idempotent, and the text leaves the screen with it.
                            .clickable { onIntent?.invoke(ViewerIntent.ErrorShown) },
                        textAlign = TextAlign.Center
                    )
                }

                uiState.pageCount > 0 -> {
                    if (uiState.isWebtoonMode) {
                        WebtoonContent(
                            uiState = uiState,
                            onPageSelected = { onIntent?.invoke(ViewerIntent.GoToPage(it)) },
                            onToggleUi = { onIntent?.invoke(ViewerIntent.ToggleUiVisibility) }
                        )
                    } else {
                        // The page-flip sound is a placeholder until R.raw.page_flip exists, to be played by
                        // MediaPlayer.create(context, R.raw.page_flip). Until then nothing plays.
                        val mediaPlayer: MediaPlayer? = null

                        val displayPageCount = if (uiState.isDoublePageMode) (uiState.pageCount + 1) / 2 else uiState.pageCount
                        val displayPageIndex = if (uiState.isDoublePageMode) uiState.currentPage / 2 else uiState.currentPage
                        // One curl state per comic and per page layout, created on the page the reader resumes at
                        // and then moved only by the two effects below (KI-08). Keyed on the current page instead,
                        // it was rebuilt on every turn, and in double-page mode it was seeded with a page index
                        // where a spread index belongs, so the reader jumped pages on opening.
                        val pageCurlState = rememberPageCurlState(
                            uiState.comicPath,
                            uiState.isDoublePageMode,
                            initialCurrent = displayPageIndex
                        )

                        LaunchedEffect(displayPageIndex) {
                            if (pageCurlState.current != displayPageIndex && displayPageIndex < displayPageCount) {
                                pageCurlState.current = displayPageIndex
                                if (uiState.isPageFlipSoundEnabled) {
                                    mediaPlayer?.start()
                                }
                            }
                        }

                        LaunchedEffect(pageCurlState.current) {
                            val targetPage = if (uiState.isDoublePageMode) pageCurlState.current * 2 else pageCurlState.current
                            if (targetPage != uiState.currentPage) {
                                onIntent?.invoke(ViewerIntent.GoToPage(targetPage))
                            }
                        }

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
                                forward = PageCurlConfig.TargetTapInteraction.Config(target = androidx.compose.ui.geometry.Rect(0.7f, 0.0f, 1.0f, 1.0f)),
                                backward = PageCurlConfig.TargetTapInteraction.Config(target = androidx.compose.ui.geometry.Rect(0.0f, 0.0f, 0.3f, 1.0f))
                            ),
                            // Handle center taps (dead zone) for UI toggling
                            onCustomTap = { size, offset ->
                                val relativeX = offset.x / size.width
                                if (relativeX > 0.3f && relativeX < 0.7f) {
                                    onIntent?.invoke(ViewerIntent.ToggleUiVisibility)
                                    true
                                } else {
                                    false
                                }
                            }
                        )

                        // Disable page navigation when zoomed to allow panning
                        LaunchedEffect(isPageNavigationLocked) {
                            val navigationEnabled = !isPageNavigationLocked
                            pageCurlConfig.dragForwardEnabled = navigationEnabled
                            pageCurlConfig.dragBackwardEnabled = navigationEnabled
                            pageCurlConfig.tapForwardEnabled = navigationEnabled
                            pageCurlConfig.tapBackwardEnabled = navigationEnabled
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
                                onTransformChange = { transform ->
                                    onIntent?.invoke(
                                        ViewerIntent.UpdateZoom(transform.scale, transform.offsetX, transform.offsetY)
                                    )
                                },
                                onGestureOwnershipChange = { isTransformGestureInProgress = it }
                            )
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(ComiquetaTheme.dimen.paddingLarge.scaled()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            stringResource(R.string.no_comic_loaded_title),
                            style = ComiquetaTheme.typography.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            stringResource(R.string.no_comic_loaded_subtitle),
                            style = ComiquetaTheme.typography.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingSmall.scaled())
                        )
                    }
                }
            }

            // Top Bar Overlay
            AnimatedVisibility(
                visible = uiState.isUiVisible,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                TopAppBar(
                    title = { Text(uiState.comicTitle) },
                    navigationIcon = {
                        IconButton(
                            onClick = { backGuard.run { navigationViewModel?.goBack() } },
                            enabled = !backGuard.isLocked
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back_icon_description)
                            )
                        }
                    },
                    actions = {
                        var showMenu by remember { mutableStateOf(false) }
                        val menuGuard = rememberBounceGuard("[Comiqueta][Viewer] Overflow menu")
                        IconButton(onClick = { menuGuard.run { showMenu = true } }, enabled = !menuGuard.isLocked) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = stringResource(CoreR.string.common_more_options)
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.set_as_cover)) },
                                // The write is guarded in the view model; its phase disables the item meanwhile.
                                enabled = !uiState.isSettingCover,
                                onClick = {
                                    showMenu = false
                                    onIntent?.invoke(ViewerIntent.SetAsCover)
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ComiquetaTheme.colorScheme.surface.copy(alpha = 0.85f)
                    )
                )
            }

            // Bottom Bar Overlay
            AnimatedVisibility(
                visible = uiState.isUiVisible && uiState.pageCount > 0,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ComiquetaTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .padding(bottom = ComiquetaTheme.dimen.paddingMedium.scaled())
                ) {
                    ThumbnailNavBar(
                        uiState = uiState,
                        onPageSelected = { onIntent?.invoke(ViewerIntent.GoToPage(it)) },
                        onLoadThumbnail = { onIntent?.invoke(ViewerIntent.LoadThumbnail(it)) }
                    )
                    Text(
                        text = stringResource(
                            R.string.page_count_format,
                            uiState.currentPage + 1,
                            uiState.pageCount
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = ComiquetaTheme.dimen.paddingSmall.scaled()),
                        textAlign = TextAlign.Center,
                        style = ComiquetaTheme.typography.typography.bodyMedium,
                        color = ComiquetaTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// --- Previews ---

@androidx.compose.ui.tooling.preview.PreviewScreenSizes
@Composable
private fun ViewerScreenContentPreview() {
    dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent {
        ViewerScreenContent(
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
            uiState = ViewerUIState(
                error = "Failed to load comic file."
            )
        )
    }
}
