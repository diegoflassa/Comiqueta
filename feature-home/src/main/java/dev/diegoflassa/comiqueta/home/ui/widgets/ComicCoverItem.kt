package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.COMIC_COVER_ASPECT_RATIO
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

internal val ComicCardShape = RoundedCornerShape(8.dp)
private const val TITLE_LINES = 2

/** A comic as its cover: the whole art in a 2:3 cell, with the title below it. Held, it opens the comic's menu. */
@Composable
fun ComicCoverItem(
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(COMIC_COVER_ASPECT_RATIO)
        ) {
            ComicArt(comic = comic, modifier = Modifier.fillMaxSize())

            // A cover can be any colour, so the marks and the menu bring their own ground
            ReadingMarks(comic)

            if (comic != null && onIntent != null) {
                ComicMenu(
                    comic = comic,
                    state = menu,
                    onIntent = onIntent,
                    modifier = Modifier.align(Alignment.TopEnd),
                    onCover = true
                )
            }
        }
        // Two lines always, so every cell of a row is as tall as the next
        Text(
            text = comic?.let { it.title ?: stringResource(R.string.unknown_title) }.orEmpty(),
            style = ComiquetaTheme.typography.typography.bodySmall,
            minLines = TITLE_LINES,
            maxLines = TITLE_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/** How far the comic was read: a bar along the foot of the cover, or a tick once it was finished. */
@Composable
private fun BoxScope.ReadingMarks(comic: Comic?) {
    val fraction = comic?.readingPosition()?.fraction
    if (comic != null && fraction != null && comic.isReadingInProgress()) {
        // The band is wider than the bar, so that the read part is edged by it and not by the art
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(ReaderColors.coverScrim)
                .padding(2.dp)
                .height(4.dp),
            color = ReaderColors.onCoverScrim,
            trackColor = Color.Transparent,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }

    if (comic?.hasBeenRead == true) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = stringResource(R.string.home_widgets_read_badge_desc),
            tint = ReaderColors.coverReadTint,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
                .background(ReaderColors.coverScrim, CircleShape)
        )
    }
}

// --- ComicCoverItem Previews ---
private val sampleComicForCoverPreview = Comic(
    title = "The Amazing Adventures of Preview Man",
    pageCount = 22
)

@Preview(name = "ComicCoverItem · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicCoverItem · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(comic = sampleComicForCoverPreview, modifier = Modifier.width(112.dp), onIntent = {})
        }
    }
}

@Preview(name = "ComicCoverItem · Read · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Read · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemReadPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview.copy(title = "Akira", hasBeenRead = true),
                modifier = Modifier.width(112.dp),
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · In Progress · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · In Progress · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicCoverItemInProgressPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview.copy(lastPageRead = 10),
                modifier = Modifier.width(128.dp),
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemNullPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(comic = null, modifier = Modifier.width(112.dp), onIntent = {})
        }
    }
}
