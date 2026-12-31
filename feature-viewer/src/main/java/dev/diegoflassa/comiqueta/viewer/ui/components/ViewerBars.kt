package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.core.R as CoreR

/** Material's own fade for what cannot be tapped. */
private const val DISABLED_ITEM_ALPHA = 0.38f

// The bars' surfaces span the window; what is on them does not stretch further than this
private val BAR_CONTENT_MAX_WIDTH = 840.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ViewerTopBar(
    uiState: ViewerUIState,
    isBackEnabled: Boolean,
    onBackClick: () -> Unit,
    onIntent: ((ViewerIntent) -> Unit)?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = uiState.isUiVisible,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        // The surface reaches under the status bar, and the bar's content keeps clear of it
        Surface(color = ReaderColors.viewerBarSurface, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.TopCenter) {
                TopAppBar(
                    modifier = Modifier
                        .widthIn(max = BAR_CONTENT_MAX_WIDTH)
                        .testTag(ViewerScreenTestTags.TOP_BAR),
                    // One line; a screen reader reads the whole of it
                    title = { Text(uiState.comicTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            enabled = isBackEnabled,
                            modifier = Modifier.testTag(ViewerScreenTestTags.BACK_BUTTON)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back_icon_description)
                            )
                        }
                    },
                    // With no comic open there is nothing to do with it
                    actions = {
                        if (uiState.openError == null) {
                            OverflowMenu(isSettingCover = uiState.isSettingCover, onIntent = onIntent)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        navigationIconContentColor = ReaderColors.viewerBarText,
                        titleContentColor = ReaderColors.viewerBarText,
                        actionIconContentColor = ReaderColors.viewerBarText
                    )
                )
            }
        }
    }
}

@Composable
private fun OverflowMenu(isSettingCover: Boolean, onIntent: ((ViewerIntent) -> Unit)?) {
    var showMenu by remember { mutableStateOf(false) }
    val menuGuard = rememberBounceGuard("[Comiqueta][Viewer] Overflow menu")
    IconButton(
        onClick = { menuGuard.run { showMenu = true } },
        enabled = !menuGuard.isLocked,
        modifier = Modifier.testTag(ViewerScreenTestTags.MENU_BUTTON)
    ) {
        Icon(
            Icons.Default.MoreVert,
            contentDescription = stringResource(CoreR.string.common_more_options)
        )
    }
    DropdownMenu(
        expanded = showMenu,
        onDismissRequest = { showMenu = false },
        // A menu casts a shadow, which would show through a translucent one
        containerColor = ReaderColors.viewerBarSurface.copy(alpha = 1f)
    ) {
        DropdownMenuItem(
            modifier = Modifier.testTag(ViewerScreenTestTags.SET_AS_COVER_ITEM),
            text = { Text(stringResource(R.string.set_as_cover)) },
            // The write is guarded in the view model; its phase disables the item meanwhile.
            enabled = !isSettingCover,
            colors = MenuDefaults.itemColors(
                textColor = ReaderColors.viewerBarText,
                disabledTextColor = ReaderColors.viewerBarText.copy(alpha = DISABLED_ITEM_ALPHA)
            ),
            onClick = {
                showMenu = false
                onIntent?.invoke(ViewerIntent.SetAsCover)
            }
        )
    }
}

@Composable
internal fun ViewerBottomBar(
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?,
    isInOneRow: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = uiState.isUiVisible && uiState.pageCount > 0,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        ViewerControls(uiState = uiState, onIntent = onIntent, isInOneRow = isInOneRow)
    }
}

/**
 * The page slider over the thumbnails, or beside them where the window is short. A surface, so that a tap between its
 * controls does not reach the page; it reaches under the navigation bar.
 */
@Composable
internal fun ViewerControls(
    uiState: ViewerUIState,
    onIntent: ((ViewerIntent) -> Unit)?,
    isInOneRow: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ReaderColors.viewerBarSurface,
        contentColor = ReaderColors.viewerBarText,
        modifier = modifier
            .fillMaxWidth()
            .testTag(ViewerScreenTestTags.BOTTOM_BAR)
    ) {
        Box(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
                .padding(bottom = ComiquetaTheme.dimen.paddingMedium.scaled()),
            contentAlignment = Alignment.Center
        ) {
            val content = Modifier
                .widthIn(max = BAR_CONTENT_MAX_WIDTH)
                .fillMaxWidth()
            val slider: @Composable (Modifier) -> Unit = { place ->
                PageSlider(
                    uiState = uiState,
                    onPageSelected = { onIntent?.invoke(ViewerIntent.GoToPage(it)) },
                    modifier = place
                )
            }
            val thumbnails: @Composable (Modifier) -> Unit = { place ->
                ThumbnailNavBar(
                    modifier = place,
                    uiState = uiState,
                    onPageSelected = { onIntent?.invoke(ViewerIntent.GoToPage(it)) },
                    onLoadThumbnail = { onIntent?.invoke(ViewerIntent.LoadThumbnail(it)) }
                )
            }
            if (isInOneRow) {
                Row(modifier = content, verticalAlignment = Alignment.CenterVertically) {
                    slider(Modifier.weight(1f))
                    thumbnails(Modifier.weight(1f))
                }
            } else {
                Column(modifier = content) {
                    slider(Modifier)
                    thumbnails(Modifier)
                }
            }
        }
    }
}

// region Previews
private val previewStateBars = ViewerUIState(comicTitle = "Saga, Vol. 1", pageCount = 10, currentPage = 2, isUiVisible = true)

@Preview(name = "ViewerBars · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerBars · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerBarsDefaultPreview() {
    ComiquetaThemeContent {
        Column {
            ViewerTopBar(uiState = previewStateBars, isBackEnabled = true, onBackClick = {}, onIntent = null)
            ViewerBottomBar(uiState = previewStateBars, onIntent = null, isInOneRow = false)
        }
    }
}
// endregion
