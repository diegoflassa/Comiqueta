package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.COMIC_COVER_ASPECT_RATIO
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

@Composable
fun ComicCoverItem(
    modifier: Modifier = Modifier,
    comic: Comic?,
    aspectRatio: Float = COMIC_COVER_ASPECT_RATIO,
    enabled: Boolean = true,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    Card(
        modifier = modifier
            .height(150.dp.scaled())
            .aspectRatio(aspectRatio)
            .clickable(enabled = enabled) { onIntent?.invoke(HomeIntent.ComicSelected(comic)) },
        border = comiquetaCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = ComiquetaTheme.dimen.paddingExtraSmall.scaled()), // 4.dp
        shape = RoundedCornerShape(ComiquetaTheme.dimen.searchRoundedCorner.scaled()) // 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = comic?.coverPath.takeIf { it?.isNotBlank() ?: false }
                        ?: comic?.filePath.takeIf { it?.isNotBlank() ?: false },
                    error = painterResource(id = R.drawable.ic_placeholder_comic),
                    placeholder = painterResource(id = R.drawable.ic_placeholder_comic)
                ),
                contentDescription = comic?.title
                    ?: stringResource(id = R.string.comic_cover_image_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // A cover can be any colour, so the marks and the menu bring their own ground
            ReadingMarks(comic)

            if (comic != null && onIntent != null) {
                ComicMenu(
                    comic = comic,
                    onIntent = onIntent,
                    modifier = Modifier.align(Alignment.TopEnd),
                    iconModifier = Modifier
                        .background(ReaderColors.coverScrim, CircleShape)
                        .padding(2.dp),
                    tint = ReaderColors.onCoverScrim
                )
            }
        }
    }
}

/** How far the comic was read: a bar along the foot of the cover, or a tick once it was finished. */
@Composable
private fun BoxScope.ReadingMarks(comic: Comic?) {
    val fraction = comic?.readingPosition()?.fraction
    if (comic != null && fraction != null && comic.isReadingInProgress()) {
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp.scaled())
                .align(Alignment.BottomCenter),
            color = ReaderColors.onCoverScrim,
            trackColor = ReaderColors.coverScrim,
        )
    }

    if (comic?.hasBeenRead == true) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = stringResource(R.string.home_widgets_read_badge_desc),
            tint = ReaderColors.coverReadTint,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp.scaled())
                .background(ReaderColors.coverScrim, CircleShape)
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

@Preview(name = "ComicCoverItem · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicCoverItemDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemDefaultDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicCoverItemNullPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = null,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Null Comic (Placeholder) · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemNullDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = null,
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Custom Aspect Ratio · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCoverItem · Custom Aspect Ratio · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicCoverItemCustomAspectRatioPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview,
                aspectRatio = 1f, // Square aspect ratio
                onIntent = {}
            )
        }
    }
}

@Preview(name = "ComicCoverItem · Custom Aspect Ratio · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCoverItemCustomAspectRatioDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            ComicCoverItem(
                comic = sampleComicForCoverPreview,
                aspectRatio = 1f, // Square aspect ratio
                onIntent = {}
            )
        }
    }
}
