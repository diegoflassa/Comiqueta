package dev.diegoflassa.comiqueta.home.ui.home

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

// Previews of a scan, running and finished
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
                scanFinished = true,
                scanResultMessage = "Scan completed successfully. Found 15 new comics.",
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
        )
    }
}
