package dev.diegoflassa.comiqueta.home.ui.home

import android.content.res.Configuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode

/** The screen the app draws, fed from plain lists, so a preview cannot drift from it. */
@Composable
internal fun HomeScreenWithLists(
    comics: List<Comic>,
    latestComics: List<Comic>,
    favoriteComics: List<Comic>,
    uiState: HomeUIState,
    listState: HomeListState? = null,
) {
    val state = HomeContentState(
        uiState = uiState,
        comics = rememberPreviewLazyPagingItems(comics),
        latestComics = rememberPreviewLazyPagingItems(latestComics),
        favoriteComics = rememberPreviewLazyPagingItems(favoriteComics),
    )
    HomeScreenContent(
        state = if (listState != null) state.copy(listState = listState) else state,
        snackbarHostState = remember { SnackbarHostState() },
    )
}

internal val sampleComics = listOf(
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
internal val sampleCategories = listOf(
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
        HomeScreenWithLists(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                viewMode = ViewMode.GRID,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
        )
    }
}

@Preview(name = "HomeScreen · With Data - Grid · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentWithComicsGridDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                viewMode = ViewMode.GRID,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
        )
    }
}

@Preview(name = "HomeScreen · With Data - List · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeScreen · With Data - List · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeScreenContentWithComicsListPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                viewMode = ViewMode.LIST,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
        )
    }
}

@Preview(name = "HomeScreen · With Data - List · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentWithComicsListDarkPreview() {
    ComiquetaThemeContent {
        HomeScreenWithLists(
            comics = sampleComics,
            latestComics = sampleComics.filter { it.isNew },
            favoriteComics = sampleComics.filter { it.isFavorite },
            uiState = HomeUIState(
                viewMode = ViewMode.LIST,
                categories = ImmutableList(sampleCategories),
                selectedCategory = sampleCategories.first()
            ),
        )
    }
}

// Previews In A Window Wider Than Tall
private val sidewaysWindow = WindowLayout(WidthClass.EXPANDED, HeightClass.COMPACT, isLandscape = true)

@Preview(name = "HomeScreen · Landscape · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420,orientation=landscape")
@Preview(name = "HomeScreen · Landscape · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240,orientation=landscape")
@Composable
private fun HomeScreenContentLandscapePreview() {
    CompositionLocalProvider(LocalWindowLayout provides sidewaysWindow) {
        ComiquetaThemeContent {
            HomeScreenWithLists(
                comics = sampleComics,
                latestComics = emptyList(),
                favoriteComics = emptyList(),
                uiState = HomeUIState(
                    viewMode = ViewMode.GRID,
                    categories = ImmutableList(sampleCategories),
                    selectedCategory = sampleCategories.first()
                ),
            )
        }
    }
}

@Preview(name = "HomeScreen · Landscape · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420,orientation=landscape", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenContentLandscapeDarkPreview() {
    CompositionLocalProvider(LocalWindowLayout provides sidewaysWindow) {
        ComiquetaThemeContent {
            HomeScreenWithLists(
                comics = sampleComics,
                latestComics = emptyList(),
                favoriteComics = emptyList(),
                uiState = HomeUIState(
                    viewMode = ViewMode.GRID,
                    categories = ImmutableList(sampleCategories),
                    selectedCategory = sampleCategories.first()
                ),
            )
        }
    }
}
