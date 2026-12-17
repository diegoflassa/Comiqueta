package dev.diegoflassa.comiqueta.home.ui.home

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

// Previews for Other States (Loading, Empty)
@Preview(name = "HomeScreen · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(isLoading = true)
        )
    }
}

@Preview(name = "HomeScreen · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(isLoading = true)
        )
    }
}

@Preview(name = "HomeScreen · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}

@Preview(name = "HomeScreen · Empty · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentEmptyDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}

@Preview(name = "HomeScreen · Scanning · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Scanning · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentScanningPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}

@Preview(name = "HomeScreen · Scanning · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentScanningDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}

@Preview(name = "HomeScreen · Scan Finished · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Scan Finished · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentScanFinishedPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}

@Preview(name = "HomeScreen · Scan Finished · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentScanFinishedDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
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
        )
    }
}
