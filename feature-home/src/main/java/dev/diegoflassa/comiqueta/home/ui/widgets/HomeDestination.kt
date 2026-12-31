package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

/** Home's destinations in the order they are shown. The bottom bar and the navigation rail both draw them from here. */
internal enum class HomeDestination(
    val tab: BottomNavItems,
    @param:StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val intent: HomeIntent,
    val testTag: String,
) {
    HOME(
        BottomNavItems.HOME, R.string.bottom_nav_home, Icons.Outlined.Home, Icons.Filled.Home,
        HomeIntent.ShowAllComics, HomeBottomAppBarTestTags.HOME
    ),
    READ(
        BottomNavItems.READ, R.string.bottom_nav_read, Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle,
        HomeIntent.ShowReadComics, HomeBottomAppBarTestTags.READ
    ),
    NEW(
        BottomNavItems.NEW, R.string.bottom_nav_new, Icons.Outlined.NewReleases, Icons.Filled.NewReleases,
        HomeIntent.ShowNewComics, HomeBottomAppBarTestTags.NEW
    ),
    FAVORITES(
        BottomNavItems.FAVORITES, R.string.bottom_nav_favorites, Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite,
        HomeIntent.ShowFavoriteComics, HomeBottomAppBarTestTags.FAVORITES
    );

    /** Whether this is the tab shown; before there is any state, that is Home. */
    fun isOpen(uiState: HomeUIState?): Boolean = tab == (uiState?.currentBottomNavItem ?: BottomNavItems.HOME)

    @Composable
    fun look(iconSize: Dp, textStyle: TextStyle) =
        BottomNavItemLook(icon, stringResource(label), iconSize, textStyle, selectedIcon)
}
