package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

private const val TITLE_LINES = 2
private val RowCoverWidth = 48.dp
private val RowCoverHeight = 72.dp

/** A comic as a row: a small cover, the title, where the reader is in it, and its menu. A tap on the row opens it. */
@Composable
fun ComicListItem(
    comic: Comic?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    val menu = rememberComicMenuState(comic)
    // A comic that has not arrived, or that nothing listens to, has no menu
    val hasMenu = comic != null && onIntent != null
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComicCardShape)
            .comicPress(
                enabled = enabled,
                menuLabel = stringResource(R.string.home_widgets_comic_menu_long_press),
                onOpen = { onIntent?.invoke(HomeIntent.ComicSelected(comic)) },
                onMenu = if (hasMenu) ({ menu.isOpen = true }) else null
            ),
        shape = ComicCardShape,
        colors = comiquetaCardColors(),
        border = comiquetaCardBorder(),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComicArt(
                comic = comic,
                modifier = Modifier
                    .size(width = RowCoverWidth, height = RowCoverHeight)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            ComicRowDetails(comic = comic, modifier = Modifier.weight(1f))
            if (comic?.hasBeenRead == true) ReadTick()
            if (comic != null && onIntent != null) {
                ComicMenu(comic = comic, state = menu, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun ComicRowDetails(comic: Comic?, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = comic?.title ?: stringResource(id = R.string.unknown_title),
            style = ComiquetaTheme.typography.typography.bodyLarge,
            color = ComiquetaTheme.colorScheme.onSurface,
            maxLines = TITLE_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        val position = comic?.readingPosition()
        // A paging placeholder (null comic) keeps an empty line, so a row does not change
        // height when its comic arrives.
        Text(
            text = position?.label().orEmpty(),
            style = ComiquetaTheme.typography.typography.bodyMedium,
            color = ComiquetaTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.testTag(ComicListItemTestTags.READING_POSITION)
        )
        val fraction = position?.fraction
        if (comic != null && fraction != null && comic.isReadingInProgress()) {
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(4.dp)
                    .testTag(ComicListItemTestTags.PROGRESS),
                color = ComiquetaTheme.colorScheme.primary,
                trackColor = ComiquetaTheme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

@Composable
private fun ReadTick() {
    Icon(
        imageVector = Icons.Default.CheckCircle,
        contentDescription = stringResource(R.string.home_widgets_read_badge_desc),
        tint = ComiquetaTheme.colorScheme.tertiary,
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .size(24.dp)
    )
}

// --- ComicListItem Previews ---
private val sampleComic = Comic(title = "Journey to the Preview Zone", lastPageRead = 10, pageCount = 22)

private val sampleComicForListItemDefault = sampleComic.copy(isNew = false, hasBeenRead = true)

private val sampleComicForListItemFavorite = sampleComic.copy(title = "The Favored One", isFavorite = true, lastPageRead = 0)

private val sampleComicForListItemLongTitle = sampleComic.copy(
    title = "The Incredibly Long and Winding Title of a Comic Book That Goes On And On And On",
    lastPageRead = 0,
    pageCount = 150
)

private val sampleComicForListItemInProgress = sampleComic.copy(title = "Halfway Through the Preview")

private val sampleComicForListItemPagesUncounted = sampleComic.copy(title = "Not Yet Counted", pageCount = 0)

@Preview(name = "ComicListItem · In Progress · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · In Progress · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · In Progress · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemInProgressPreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = sampleComicForListItemInProgress, onIntent = {}) }
    }
}

@Preview(name = "ComicListItem · Pages Uncounted · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Pages Uncounted · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemPagesUncountedPreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = sampleComicForListItemPagesUncounted, onIntent = {}) }
    }
}

@Preview(name = "ComicListItem · Read · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Read · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Read · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemReadPreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = sampleComicForListItemDefault, onIntent = {}) }
    }
}

@Preview(name = "ComicListItem · Favorite · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Favorite · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicListItemFavoritePreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = sampleComicForListItemFavorite, onIntent = {}) }
    }
}

@Preview(name = "ComicListItem · Long Title · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Long Title · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Long Title · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemLongTitlePreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = sampleComicForListItemLongTitle, onIntent = {}) }
    }
}

@Preview(name = "ComicListItem · Null Comic (Placeholder) · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Null Comic (Placeholder) · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemNullPreview() {
    ComiquetaThemeContent {
        Surface { ComicListItem(comic = null, onIntent = {}) }
    }
}
