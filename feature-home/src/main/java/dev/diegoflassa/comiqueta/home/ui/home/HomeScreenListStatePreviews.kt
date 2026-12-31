package dev.diegoflassa.comiqueta.home.ui.home

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

// Previews of what the list says when it has no comics to show
@Preview(name = "HomeScreen · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(),
            listState = HomeListState.LOADING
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
            uiState = HomeUIState(),
            listState = HomeListState.LOADING
        )
    }
}

@Preview(name = "HomeScreen · Load Error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · Load Error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentLoadErrorPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(categories = ImmutableList(sampleCategories)),
            listState = HomeListState.LOAD_ERROR
        )
    }
}

@Preview(name = "HomeScreen · Load Error · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentLoadErrorDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(categories = ImmutableList(sampleCategories)),
            listState = HomeListState.LOAD_ERROR
        )
    }
}

@Preview(name = "HomeScreen · No Results · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · No Results · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentNoResultsPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(categories = ImmutableList(sampleCategories), selectedCategory = sampleCategories.last())
        )
    }
}

@Preview(name = "HomeScreen · No Results · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentNoResultsDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = emptyList(),
            latestComics = emptyList(),
            favoriteComics = emptyList(),
            uiState = HomeUIState(categories = ImmutableList(sampleCategories), selectedCategory = sampleCategories.last())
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
