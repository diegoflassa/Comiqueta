package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

@Composable
fun HomeBottomAppBar(
    modifier: Modifier = Modifier,
    uiState: HomeUIState? = null,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeBottomBarBody(uiState = uiState, onIntent = onIntent)
        // The bar's colour runs under the system navigation bar while its items stay above it.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ComiquetaTheme.colorScheme.surface)
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
        )
    }
}

/**
 * The 360 x 56 design at its upright size: the cut-out body across the width it is given, its four destinations and
 * the action.
 */
@Composable
private fun HomeBottomBarBody(uiState: HomeUIState?, onIntent: ((HomeIntent) -> Unit)?) {
    val windowSize = LocalWindowInfo.current.containerSize
    val windowShortSide = with(LocalDensity.current) { minOf(windowSize.width, windowSize.height).toDp() }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (!maxWidth.value.isFinite() || maxWidth <= 0.dp) {
            return@BoxWithConstraints
        }
        val geometry = remember(maxWidth, windowShortSide) {
            HomeBottomBarGeometry.fromWidth(maxWidth, windowShortSide)
        }
        val navTextStyle = ComiquetaTheme.typography.bottomAppBarText.let { style ->
            style.copy(
                fontSize = style.fontSize * geometry.scale,
                lineHeight = style.lineHeight * geometry.scale,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(geometry.occupiedHeight)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(geometry.bodyHeight)
                    .testTag(HomeBottomAppBarTestTags.BODY)
                    .background(
                        color = ComiquetaTheme.colorScheme.surface,
                        shape = ComiquetaTheme.shapes.bottomBarShape
                    )
            )
            HomeDestinationsRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(geometry.bodyHeight),
                uiState = uiState,
                geometry = geometry,
                textStyle = navTextStyle,
                onIntent = onIntent,
            )
            AddFolderButton(
                modifier = Modifier.align(Alignment.TopCenter),
                uiState = uiState,
                geometry = geometry,
                onIntent = onIntent,
            )
        }
    }
}

/** Two destinations on each side of the cut-out. */
@Composable
private fun HomeDestinationsRow(
    modifier: Modifier,
    uiState: HomeUIState?,
    geometry: HomeBottomBarGeometry,
    textStyle: TextStyle,
    onIntent: ((HomeIntent) -> Unit)?,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrowseDestinations(uiState, geometry.navIconSize, textStyle, onIntent)
        }
        Spacer(modifier = Modifier.width(geometry.cutoutWidth))
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShelfDestinations(uiState, geometry.navIconSize, textStyle, onIntent)
        }
    }
}

@Composable
private fun RowScope.BrowseDestinations(
    uiState: HomeUIState?,
    iconSize: Dp,
    textStyle: TextStyle,
    onIntent: ((HomeIntent) -> Unit)?,
) {
    BottomNavItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(HomeBottomAppBarTestTags.HOME),
        icon = Icons.Outlined.Home,
        contentDescription = stringResource(R.string.bottom_nav_home),
        label = stringResource(R.string.bottom_nav_home),
        type = BottomNavItems.HOME,
        isSelected = uiState == null || uiState.currentBottomNavItem == BottomNavItems.HOME,
        iconSize = iconSize,
        textStyle = textStyle,
    ) { onIntent?.invoke(HomeIntent.ShowAllComics) }
    BottomNavItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(HomeBottomAppBarTestTags.CATALOG),
        icon = Icons.AutoMirrored.Outlined.LibraryBooks,
        contentDescription = stringResource(R.string.bottom_nav_catalog),
        label = stringResource(R.string.bottom_nav_catalog),
        type = BottomNavItems.CATALOG,
        isSelected = uiState?.currentBottomNavItem == BottomNavItems.CATALOG,
        iconSize = iconSize,
        textStyle = textStyle,
    ) { onIntent?.invoke(HomeIntent.ShowReadComics) }
}

@Composable
private fun RowScope.ShelfDestinations(
    uiState: HomeUIState?,
    iconSize: Dp,
    textStyle: TextStyle,
    onIntent: ((HomeIntent) -> Unit)?,
) {
    BottomNavItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(HomeBottomAppBarTestTags.BOOKMARKS),
        icon = Icons.Outlined.Bookmark,
        contentDescription = stringResource(R.string.bottom_nav_bookmarks),
        label = stringResource(R.string.bottom_nav_bookmarks),
        type = BottomNavItems.BOOKMARKS,
        isSelected = uiState?.currentBottomNavItem == BottomNavItems.BOOKMARKS,
        iconSize = iconSize,
        textStyle = textStyle,
    ) { onIntent?.invoke(HomeIntent.ShowNewComics) }
    BottomNavItem(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(HomeBottomAppBarTestTags.FAVORITES),
        icon = Icons.Outlined.Favorite,
        contentDescription = stringResource(R.string.bottom_nav_favorites),
        label = stringResource(R.string.bottom_nav_favorites),
        type = BottomNavItems.FAVORITES,
        isSelected = uiState?.currentBottomNavItem == BottomNavItems.FAVORITES,
        iconSize = iconSize,
        textStyle = textStyle,
    ) { onIntent?.invoke(HomeIntent.ShowFavoriteComics) }
}

@Composable
private fun AddFolderButton(
    modifier: Modifier,
    uiState: HomeUIState?,
    geometry: HomeBottomBarGeometry,
    onIntent: ((HomeIntent) -> Unit)?,
) {
    FloatingActionButton(
        // The early return is this FAB's `enabled` (an M3 FAB takes none), read from the phase of the
        // ViewModel's add-folder ActionGuard, which claims, blocks and logs (UI_RULES §19).
        onClick = {
            if (uiState?.isAddFolderInFlight == true) return@FloatingActionButton
            onIntent?.invoke(HomeIntent.AddFolderClicked)
        },
        modifier = modifier
            .size(geometry.circleDiameter)
            .zIndex(1f)
            .testTag(HomeBottomAppBarTestTags.ACTION),
        shape = CircleShape,
        containerColor = ComiquetaTheme.colorScheme.primary,
        contentColor = ComiquetaTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
    ) {
        Icon(
            modifier = Modifier.size(geometry.actionIconSize),
            imageVector = Icons.Filled.Add,
            contentDescription = stringResource(R.string.add_fab_description)
        )
    }
}

// --- HomeBottomAppBar Previews ---
@Preview(name = "HomeBottomAppBar · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeBottomAppBar · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeBottomAppBarDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            HomeBottomAppBar(
                onIntent = {}
            )
        }
    }
}

@Preview(name = "HomeBottomAppBar · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeBottomAppBarDefaultDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            HomeBottomAppBar(
                onIntent = {}
            )
        }
    }
}

// --- EmptyStateContent Previews ---
@Preview(name = "EmptyStateContent · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "EmptyStateContent · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun EmptyStateContentDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            EmptyStateContent(
                onIntent = {}
            )
        }
    }
}

@Preview(name = "EmptyStateContent · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyStateContentDefaultDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            EmptyStateContent(
                onIntent = {}
            )
        }
    }
}
