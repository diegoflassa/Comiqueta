package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comicListItemIconColor
import dev.diegoflassa.comiqueta.core.theme.comicListItemSubtitleTextColor
import dev.diegoflassa.comiqueta.core.theme.comicListItemTitleTextColor
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.COMIC_COVER_ASPECT_RATIO
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

// The chevron that says a row opens is half as wide as it is tall
private const val CHEVRON_ASPECT_RATIO = 0.5f

@Composable
fun ComicListItem(
    comic: Comic?,
    aspectRatio: Float = COMIC_COVER_ASPECT_RATIO,
    enabled: Boolean = true,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = ComiquetaTheme.dimen.paddingLarge.scaled(),
                vertical = ComiquetaTheme.dimen.paddingExtraSmall.scaled()
            )
            .clickable(enabled = enabled) { onIntent?.invoke(HomeIntent.ComicSelected(comic)) },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp.scaled())
    ) {
        Row(
            modifier = Modifier
                .padding(ComiquetaTheme.dimen.paddingSmall.scaled()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComicRowCover(comic = comic, aspectRatio = aspectRatio)
            Spacer(modifier = Modifier.width(8.dp.scaled()))
            ComicRowDetails(comic = comic, modifier = Modifier.weight(1f))
            ComicRowEndIcon(hasBeenRead = comic?.hasBeenRead == true)
            if (comic != null && onIntent != null) ComicMenu(comic = comic, onIntent = onIntent)
        }
    }
}

@Composable
private fun ComicRowCover(comic: Comic?, aspectRatio: Float) {
    Image(
        painter = rememberAsyncImagePainter(
            model = comic?.coverPath?.takeIf { it.isNotBlank() }
                ?: comic?.filePath?.takeIf { it.isNotBlank() },
            error = painterResource(id = R.drawable.ic_placeholder_comic),
            placeholder = painterResource(id = R.drawable.ic_placeholder_comic)
        ),
        // The title is beside it, and a reader would hear it twice
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .width(ComiquetaTheme.dimen.inputHeight.scaled()) // 40.dp
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(4.dp.scaled()))
    )
}

@Composable
private fun ComicRowDetails(comic: Comic?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = comic?.title ?: stringResource(id = R.string.unknown_title),
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = ComiquetaTheme.colorScheme.comicListItemTitleTextColor,
            maxLines = 1,
        )
        val position = comic?.readingPosition()
        // A paging placeholder (null comic) keeps an empty line, so a row does not change
        // height when its comic arrives.
        Text(
            text = position?.label().orEmpty(),
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = ComiquetaTheme.colorScheme.comicListItemSubtitleTextColor,
            maxLines = 1,
            modifier = Modifier.testTag(ComicListItemTestTags.READING_POSITION)
        )
        val fraction = position?.fraction
        if (comic != null && fraction != null && comic.isReadingInProgress()) {
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp.scaled())
                    .height(4.dp.scaled())
                    .testTag(ComicListItemTestTags.PROGRESS),
                color = ComiquetaTheme.colorScheme.primary,
                trackColor = ComiquetaTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}

/** A read comic ends its row with a tick; any other with the chevron that says it opens. */
@Composable
private fun ComicRowEndIcon(hasBeenRead: Boolean) {
    if (hasBeenRead) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = stringResource(R.string.home_widgets_read_badge_desc),
            tint = Color.Green,
            modifier = Modifier
                .padding(horizontal = 8.dp.scaled())
                .width(20.dp.scaled())
                .aspectRatio(1f)
        )
    } else {
        Icon(
            painter = rememberVectorPainter(Icons.Default.ChevronRight),
            // It only says that the row opens, which a reader already hears
            contentDescription = null,
            tint = ComiquetaTheme.colorScheme.comicListItemIconColor,
            modifier = Modifier
                .width(25.dp.scaled())
                .aspectRatio(CHEVRON_ASPECT_RATIO)
        )
    }
}

// --- ComicCoverItem Previews ---
private val sampleComicForCoverPreview = Comic(
    filePath = "",
    title = "The Amazing Adventures of Preview Man",
    coverPath = "",
    author = "AI Author",
    categoryId = 1L,
    isFavorite = false,
    isNew = true,
    hasBeenRead = false,
    lastPageRead = 0,
    lastModified = System.currentTimeMillis(),
    created = System.currentTimeMillis() - 86400000L, // approx 1 day ago
    pageCount = 22
)

// --- ComicListItem Previews ---
private val sampleComicForListItemDefault = sampleComicForCoverPreview.copy(
    title = "Journey to the Preview Zone",
    author = "A. Writer",
    isNew = false,
    hasBeenRead = true,
    lastPageRead = 10
)

private val sampleComicForListItemFavorite = sampleComicForCoverPreview.copy(
    title = "The Favored One",
    author = "B. Author",
    isFavorite = true,
    isNew = false
)

private val sampleComicForListItemLongTitleNoAuthor = sampleComicForCoverPreview.copy(
    title = "The Incredibly Long and Winding Title of a Comic Book That Goes On And On And On",
    author = null,
    pageCount = 150
)

private val sampleComicForListItemInProgress = sampleComicForCoverPreview.copy(
    title = "Halfway Through the Preview",
    isNew = false,
    lastPageRead = 10
)

private val sampleComicForListItemPagesUncounted = sampleComicForListItemInProgress.copy(
    title = "Not Yet Counted",
    pageCount = 0
)

@Preview(name = "ComicListItem · In Progress · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · In Progress · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · In Progress · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemInProgressPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = sampleComicForListItemInProgress,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicListItem · Pages Uncounted · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Pages Uncounted · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemPagesUncountedPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = sampleComicForListItemPagesUncounted,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicListItem · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = sampleComicForListItemDefault,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicListItem · Favorite · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Favorite · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Favorite · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemFavoritePreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = sampleComicForListItemFavorite,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicListItem · Long Title, No Author · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Long Title, No Author · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Long Title, No Author · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemLongTitleNoAuthorPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = sampleComicForListItemLongTitleNoAuthor,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicListItem · Null Comic (Placeholder) · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicListItem · Null Comic (Placeholder) · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicListItem · Null Comic (Placeholder) · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicListItemNullPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicListItem(
                comic = null,
                onIntent = {}
            )
        }
    }
}
