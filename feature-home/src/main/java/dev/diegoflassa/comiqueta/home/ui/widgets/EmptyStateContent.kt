package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.EmptyState
import dev.diegoflassa.comiqueta.core.ui.widgets.StateAction
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

@StringRes
private fun BottomNavItems.emptyMessage(): Int = when (this) {
    BottomNavItems.HOME -> R.string.empty_state_message
    BottomNavItems.READ -> R.string.home_widgets_empty_read
    BottomNavItems.NEW -> R.string.home_widgets_empty_new
    BottomNavItems.FAVORITES -> R.string.home_widgets_empty_favorites
}

private fun BottomNavItems.emptyIcon(): ImageVector = when (this) {
    BottomNavItems.HOME -> Icons.Outlined.CreateNewFolder
    BottomNavItems.READ -> Icons.Outlined.CheckCircle
    BottomNavItems.NEW -> Icons.Outlined.NewReleases
    BottomNavItems.FAVORITES -> Icons.Outlined.FavoriteBorder
}

/** An empty library, which offers to add a folder, or a tab that no comic is in yet. */
@Composable
fun EmptyStateContent(
    modifier: Modifier = Modifier,
    tab: BottomNavItems = BottomNavItems.HOME,
    addFolderInFlight: Boolean = false,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    // A tab that shows part of the library is not empty for want of a folder
    val addFolder = if (tab == BottomNavItems.HOME) {
        StateAction(stringResource(R.string.add_folder_button), "[Comiqueta][Home] Add folder") {
            // Ignored while a folder is being added; the ViewModel's ActionGuard claims and logs too (UI_RULES §19)
            if (!addFolderInFlight) onIntent?.invoke(HomeIntent.AddFolderClicked)
        }
    } else {
        null
    }
    EmptyState(
        title = stringResource(R.string.empty_state_title),
        message = stringResource(tab.emptyMessage()),
        modifier = modifier,
        icon = tab.emptyIcon(),
        action = addFolder
    )
}

// region Previews
@Preview(name = "EmptyStateContent · Library · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "EmptyStateContent · Library · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun EmptyStateContentLibraryPreview() {
    ComiquetaThemeContent { Surface { EmptyStateContent() } }
}

@Preview(name = "EmptyStateContent · Favorites · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "EmptyStateContent · Favorites · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun EmptyStateContentFavoritesPreview() {
    ComiquetaThemeContent { Surface { EmptyStateContent(tab = BottomNavItems.FAVORITES) } }
}
// endregion
