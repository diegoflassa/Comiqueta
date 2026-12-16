package dev.diegoflassa.comiqueta.home.ui.home

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import kotlinx.coroutines.flow.flowOf

/**
 * Helper function to create LazyPagingItems for Composable Previews.
 *
 * @param items The list of items to display in the preview.
 * @return LazyPagingItems<T> ready for preview.
 */
@Composable
fun <T : Any> rememberPreviewLazyPagingItems(
    items: List<T>,
    onItemsLoaded: ((Int) -> Unit)? = null
): LazyPagingItems<T> {
    val pagingData = remember { PagingData.from(items) }
    val flow = remember { flowOf(pagingData) }
    val lazyPagingItems = flow.collectAsLazyPagingItems()

    LaunchedEffect(lazyPagingItems.itemCount) {
        if (lazyPagingItems.itemCount > 0) {
            onItemsLoaded?.invoke(lazyPagingItems.itemCount)
        }
    }

    return lazyPagingItems
}

private val sampleComics = listOf(
    Comic(
        filePath = "file:///comic1",
        title = "Comic Adventure 1",
        isFavorite = true,
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+1"
    ),
    Comic(
        filePath = "file:///comic2",
        title = "Mystery of the Void",
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+2"
    ),
    Comic(
        filePath = "file:///comic3",
        title = "Chronicles of Code",
        isFavorite = false,
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+3"
    ),
    Comic(
        filePath = "file:///comic4",
        title = "Epic Tales",
        isFavorite = true,
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+4"
    )
)
private val sampleCategories = listOf(
    Category(id = 1, name = "All", createdAt = 0),
    Category(id = 2, name = "Sci-Fi", createdAt = 0),
    Category(id = 3, name = "Fantasy", createdAt = 0)
)

// Previews With Data
@Preview(name = "HomeScreen · With Data - Grid · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · With Data - Grid · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentWithComicsGridPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · With Data - Grid · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentWithComicsGridDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · With Data - List · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · With Data - List · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentWithComicsListPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                viewMode = ViewMode.LIST,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · With Data - List · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentWithComicsListDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                viewMode = ViewMode.LIST,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

// Previews for Other States (Loading, Empty)
@Preview(name = "HomeScreen · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(isLoading = true), onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(isLoading = true), onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(
                isLoading = false,
                categories = ImmutableList(
                    listOf(
                        Category(
                            id = 1L,
                            name = "All",
                            createdAt = 0
                        )
                    )
                ),
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Empty · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentEmptyDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(
                isLoading = false,
                categories = ImmutableList(
                    listOf(
                        Category(
                            id = 1L,
                            name = "All",
                            createdAt = 0
                        )
                    )
                ),
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Scanning · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Scanning · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentScanningPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                isScanningFolders = true,
                scanProgress = 45,
                scanTotalFiles = 100,
                scanProcessedFiles = 45,
                currentComicName = "Amazing Spider-Man #300.cbr",
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Scanning · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentScanningDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                isScanningFolders = true,
                scanProgress = 45,
                scanTotalFiles = 100,
                scanProcessedFiles = 45,
                currentComicName = "Amazing Spider-Man #300.cbr",
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Scan Finished · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Scan Finished · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentScanFinishedPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                scanFinished = true,
                scanResultMessage = "Scan completed successfully. Found 15 new comics.",
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "HomeScreen · Scan Finished · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentScanFinishedDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenContentForPreview(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                isLoading = false,
                scanFinished = true,
                scanResultMessage = "Scan completed successfully. Found 15 new comics.",
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
            onIntent = {}
        )
    }
}
