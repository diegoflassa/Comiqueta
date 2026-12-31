package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
        TopAppBar(
            modifier = Modifier.testTag(ViewerScreenTestTags.TOP_BAR),
            title = { Text(uiState.comicTitle) },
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
            actions = { if (uiState.openError == null) OverflowMenu(isSettingCover = uiState.isSettingCover, onIntent = onIntent) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = ReaderColors.viewerBarSurface,
                navigationIconContentColor = ReaderColors.viewerBarText,
                titleContentColor = ReaderColors.viewerBarText,
                actionIconContentColor = ReaderColors.viewerBarText
            )
        )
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
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = uiState.isUiVisible && uiState.pageCount > 0,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ReaderColors.viewerBarSurface)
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
                color = ReaderColors.viewerBarTextSecondary
            )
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
            ViewerBottomBar(uiState = previewStateBars, onIntent = null)
        }
    }
}
// endregion
