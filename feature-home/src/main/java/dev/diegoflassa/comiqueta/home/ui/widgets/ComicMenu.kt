package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

/**
 * A tap opens the comic; held, it opens the comic's menu, with the vibration of a long press and [menuLabel] as the
 * name a screen reader gives the action. With no [onMenu] there is nothing to hold for.
 */
internal fun Modifier.comicPress(
    enabled: Boolean,
    menuLabel: String,
    onOpen: () -> Unit,
    onMenu: (() -> Unit)?
): Modifier = combinedClickable(
    enabled = enabled,
    onLongClickLabel = menuLabel.takeIf { onMenu != null },
    // §19 exempt: holding opens a menu, which then covers the comic
    onLongClick = onMenu,
    onClick = onOpen
)

/** Whether a comic's menu is open. The comic holds it, as its button and a long press on it open the same menu. */
@Stable
internal class ComicMenuState {
    var isOpen by mutableStateOf(false)
}

@Composable
internal fun rememberComicMenuState(comic: Comic?): ComicMenuState = remember(comic?.filePath) { ComicMenuState() }

/**
 * The button on a comic that opens what can be done with it: the favourite mark and the category. [onCover], the icon
 * brings its own ground, as a cover can be any colour; the button keeps its full touch target either way.
 */
@Composable
internal fun ComicMenu(
    comic: Comic,
    state: ComicMenuState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
    onCover: Boolean = false,
) {
    val choose: (HomeIntent) -> Unit = { intent ->
        state.isOpen = false
        onIntent(intent)
    }
    Box(modifier = modifier) {
        // §19 exempt: opening the menu again changes nothing, and the menu then covers the button.
        IconButton(onClick = { state.isOpen = true }, modifier = Modifier.testTag(ComicMenuTestTags.BUTTON)) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(
                    R.string.home_widgets_comic_menu_desc,
                    comic.title ?: stringResource(R.string.unknown_title)
                ),
                tint = if (onCover) ReaderColors.onCoverScrim else ComiquetaTheme.colorScheme.onSurfaceVariant,
                modifier = if (onCover) {
                    Modifier
                        .background(ReaderColors.coverScrim, CircleShape)
                        .padding(2.dp)
                } else {
                    Modifier
                }
            )
        }
        DropdownMenu(expanded = state.isOpen, onDismissRequest = { state.isOpen = false }) {
            // §19: each entry closes the menu it is in, and the ViewModel's guard drops a second change
            ComicMenuEntry(
                text = stringResource(
                    if (comic.isFavorite) R.string.home_widgets_favorite_remove else R.string.home_widgets_favorite_add
                ),
                icon = if (comic.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                tag = ComicMenuTestTags.FAVORITE
            ) { choose(HomeIntent.SetFavorite(comic, !comic.isFavorite)) }
            ComicMenuEntry(
                text = stringResource(R.string.home_widgets_choose_category),
                icon = Icons.AutoMirrored.Outlined.Label,
                tag = ComicMenuTestTags.CATEGORY
            ) { choose(HomeIntent.ChooseCategory(comic)) }
        }
    }
}

@Composable
private fun ComicMenuEntry(text: String, icon: ImageVector, tag: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        // The text beside it says it
        leadingIcon = { Icon(icon, contentDescription = null) },
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        colors = MenuDefaults.itemColors(leadingIconColor = ComiquetaTheme.colorScheme.onSurface)
    )
}

// region Previews
@Preview(name = "ComicMenu · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicMenu · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicMenu · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicMenuPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicMenu(
                comic = Comic(title = "The Amazing Adventures of Preview Man"),
                state = ComicMenuState(),
                onIntent = {}
            )
        }
    }
}
// endregion
