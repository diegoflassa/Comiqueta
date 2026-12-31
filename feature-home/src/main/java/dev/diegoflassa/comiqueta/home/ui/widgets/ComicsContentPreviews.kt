package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems

private val sampleComicsForPagingPreview = listOf(
    Comic(filePath = "file:///comic1", title = "Comic Adventure 1", isFavorite = true),
    Comic(filePath = "file:///comic2", title = "Mystery of the Void")
)

@Preview(name = "ComicsContent · List · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicsContent · List · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicsContentListPreview() {
    ComiquetaThemeContent {
        Surface { PreviewPage(ViewMode.LIST) }
    }
}

@Preview(name = "ComicsContent · Grid · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicsContent · Grid · Tablet · Dark", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicsContentGridPreview() {
    ComiquetaThemeContent(darkTheme = true) {
        Surface { PreviewPage(ViewMode.GRID) }
    }
}

@Composable
private fun PreviewPage(viewMode: ViewMode) {
    val pagingItems = rememberPreviewLazyPagingItems(sampleComicsForPagingPreview)
    ComicsContent(
        state = HomeContentState(
            uiState = HomeUIState(viewMode = viewMode),
            comics = pagingItems,
            latestComics = pagingItems,
            favoriteComics = pagingItems,
        ),
        windowLayout = rememberWindowLayout(),
        onIntent = {}
    )
}
