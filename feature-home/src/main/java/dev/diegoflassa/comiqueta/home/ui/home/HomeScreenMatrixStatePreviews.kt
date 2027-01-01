package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaStatePreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicCategoryDialog
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicMenu
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicMenuState

// Home's states on a phone and a tablet (PREVIEW_STANDARD.md §1.2)

private const val LONG_TITLE = "The Extraordinary and Entirely True Adventures of the Midnight Cartographer, Vol. 12"

@Composable
private fun HomeState(
    uiState: HomeUIState = matrixHomeState(),
    titles: List<String>? = null,
    listState: HomeListState? = null,
    onTop: @Composable () -> Unit = {},
) {
    val comics = titles?.let { matrixComics(it) }.orEmpty()
    ScreenPreview {
        DrawnCovers {
            Box(modifier = Modifier.fillMaxSize()) {
                HomeScreenWithLists(
                    comics = comics,
                    latestComics = emptyList(),
                    favoriteComics = emptyList(),
                    uiState = uiState,
                    listState = listState,
                )
                onTop()
            }
        }
    }
}

private val shownTitles = listOf("Saga, Vol. 1", "Watchmen", "Akira, Book 3", "Bone", "Maus", "Monstress")

@ComiquetaStatePreviews
@Composable
private fun HomeStateFirstLoadPreview() {
    HomeState(uiState = HomeUIState(), listState = HomeListState.LOADING)
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateLoadErrorPreview() {
    HomeState(listState = HomeListState.LOAD_ERROR)
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateEmptyLibraryPreview() {
    HomeState(uiState = HomeUIState(categories = ImmutableList(sampleCategories.take(n = 1))))
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateNoResultPreview() {
    HomeState(uiState = matrixHomeState().copy(selectedCategory = sampleCategories.last()))
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateScanningPreview() {
    HomeState(
        uiState = matrixHomeState().copy(
            isScanningFolders = true,
            scanProgress = 45,
            scanTotalFiles = 100,
            scanProcessedFiles = 45,
            currentFolderName = "Comics",
            currentComicName = "The Amazing Spider-Man #300.cbr",
        ),
        titles = shownTitles,
    )
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateComicMenuPreview() {
    val menu = remember { ComicMenuState().apply { isOpen = true } }
    HomeState(titles = shownTitles) {
        Box(modifier = Modifier.fillMaxSize().padding(top = 260.dp), contentAlignment = Alignment.TopCenter) {
            ComicMenu(comic = matrixComics(shownTitles).first(), state = menu, onIntent = {})
        }
    }
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateCategoryChoicePreview() {
    HomeState(titles = shownTitles) {
        ComicCategoryDialog(comic = matrixComics(shownTitles).first(), categories = sampleCategories, onIntent = {})
    }
}

@ComiquetaStatePreviews
@Composable
private fun HomeStateLongTitlesPreview() {
    HomeState(uiState = matrixHomeState(ViewMode.LIST), titles = listOf(LONG_TITLE, "$LONG_TITLE (second printing)", "Bone"))
}
