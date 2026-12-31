package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems

private val PhoneCoverWidth = 112.dp
private val WideCoverWidth = 128.dp
private val HintHeight = 2.dp
private val HintThumbWidth = 24.dp

/** A bias runs from -1, the start, to 1, the end. */
private const val BIAS_SPAN = 2f

/** A shelf of covers. A mark below says where the row stands, and only when there is more of it than is in sight. */
@Composable
fun HorizontalComicsRow(
    comics: LazyPagingItems<Comic>,
    windowLayout: WindowLayout,
    modifier: Modifier = Modifier,
    itemsEnabled: Boolean = true,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    if (comics.itemCount == 0) return

    val rowState = rememberLazyListState()
    val hintPosition by remember(rowState) { derivedStateOf { rowState.hintPosition() } }
    val coverWidth = if (windowLayout.widthClass == WidthClass.COMPACT) PhoneCoverWidth else WideCoverWidth

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = rowState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = windowLayout.sideMargin),
            horizontalArrangement = Arrangement.spacedBy(ComicGridGap)
        ) {
            items(
                count = comics.itemCount,
                key = comics.itemKey { it.filePath },
                contentType = comics.itemContentType()
            ) { index ->
                ComicCoverItem(
                    comic = comics[index],
                    modifier = Modifier.width(coverWidth),
                    enabled = itemsEnabled,
                    onIntent = onIntent
                )
            }
        }

        hintPosition?.let {
            ScrollHint(position = it, modifier = Modifier.padding(horizontal = windowLayout.sideMargin, vertical = 8.dp))
        }
    }
}

/** How far the row is from its start to its end, by the first comic in sight; null when it cannot scroll. */
private fun LazyListState.hintPosition(): Float? = when {
    !canScrollForward && !canScrollBackward -> null
    !canScrollForward -> 1f
    else -> {
        val lastFirst = (layoutInfo.totalItemsCount - layoutInfo.visibleItemsInfo.size + 1).coerceAtLeast(1)
        (firstVisibleItemIndex.toFloat() / lastFirst).coerceIn(0f, 1f)
    }
}

/** A track with a thumb [position] of the way along it. It says nothing a screen reader needs. */
@Composable
private fun ScrollHint(position: Float, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HintHeight)
            .background(ComiquetaTheme.colorScheme.surfaceContainerHighest, shape)
            .testTag(HomeScreenTestTags.SHELF_SCROLL_HINT)
    ) {
        Box(
            modifier = Modifier
                .align(BiasAlignment(horizontalBias = position * BIAS_SPAN - 1, verticalBias = 0f))
                .size(width = HintThumbWidth, height = HintHeight)
                .background(ComiquetaTheme.colorScheme.onSurfaceVariant, shape)
                .testTag(HomeScreenTestTags.SHELF_SCROLL_THUMB)
        )
    }
}

// region Previews
private const val PREVIEW_COMICS = 15
private val previewComics = List(PREVIEW_COMICS) { index ->
    Comic(
        filePath = "file:///preview/comic_$index.cbz",
        title = "The Epic Saga of The Universe Part ${index + 1}",
        pageCount = 100,
        hasBeenRead = index == 1,
        lastPageRead = if (index == 0) 40 else 0
    )
}

@Preview(name = "HorizontalComicsRow · Many Items · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HorizontalComicsRow · Many Items · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "HorizontalComicsRow · Many Items · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HorizontalComicsRowManyItemsPreview() {
    ComiquetaThemeContent {
        Surface {
            HorizontalComicsRow(
                comics = rememberPreviewLazyPagingItems(previewComics),
                windowLayout = rememberWindowLayout(),
                onIntent = {}
            )
        }
    }
}

@Preview(name = "HorizontalComicsRow · Nothing To Scroll · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HorizontalComicsRow · Nothing To Scroll · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HorizontalComicsRowFewItemsPreview() {
    ComiquetaThemeContent {
        Surface {
            HorizontalComicsRow(
                comics = rememberPreviewLazyPagingItems(previewComics.take(2)),
                windowLayout = rememberWindowLayout(),
                onIntent = {}
            )
        }
    }
}
// endregion
