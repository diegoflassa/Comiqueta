package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaBookPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaLargeTextPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaScreenPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.PreviewFold
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview
import dev.diegoflassa.comiqueta.core.ui.preview.previewArt
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode

// Home on every window size (PREVIEW_STANDARD.md §1.2)

private val matrixTitles = listOf(
    "Saga, Vol. 1", "Watchmen", "The Amazing Spider-Man #42", "Akira, Book 3", "Bone", "Sandman: Preludes and Nocturnes",
    "Maus", "Persepolis", "Hellboy: Seed of Destruction", "Monstress", "Paper Girls", "Daytripper",
)

/** Comics with invented places; their covers are drawn by [DrawnCovers]. */
internal fun matrixComics(titles: List<String> = matrixTitles): List<Comic> = titles.mapIndexed { index, title ->
    Comic(filePath = "file:///matrix/$index", title = title, isFavorite = index % 3 == 0, coverPath = "cover-$index")
}

internal fun matrixHomeState(viewMode: ViewMode = ViewMode.GRID) = HomeUIState(
    viewMode = viewMode,
    categories = ImmutableList(sampleCategories),
    selectedCategory = sampleCategories.first()
)

/** Hands each cover a drawing, as a preview loads nothing. */
@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun DrawnCovers(content: @Composable () -> Unit) {
    val handler = AsyncImagePreviewHandler { request ->
        previewArt(request.data.toString().substringAfterLast('-').toIntOrNull() ?: 0).asAndroidBitmap().asImage()
    }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler, content = content)
}

@Composable
private fun HomeMatrix(viewMode: ViewMode, fold: PreviewFold = PreviewFold.NONE) {
    val comics = matrixComics()
    ScreenPreview(fold) {
        DrawnCovers {
            HomeScreenWithLists(
                comics = comics,
                latestComics = comics.take(n = 5),
                favoriteComics = comics.filter { it.isFavorite },
                uiState = matrixHomeState(viewMode),
            )
        }
    }
}

@ComiquetaScreenPreviews
@Composable
private fun HomeMatrixListPreview() {
    HomeMatrix(ViewMode.LIST)
}

@ComiquetaScreenPreviews
@Composable
private fun HomeMatrixGridPreview() {
    HomeMatrix(ViewMode.GRID)
}

@ComiquetaLargeTextPreviews
@Composable
private fun HomeMatrixLargeTextPreview() {
    HomeMatrix(ViewMode.GRID)
}

@ComiquetaBookPreviews
@Composable
private fun HomeMatrixBookPreview() {
    HomeMatrix(ViewMode.GRID, PreviewFold.BOOK)
}
