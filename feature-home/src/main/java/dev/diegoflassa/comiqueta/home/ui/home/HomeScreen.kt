package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel

const val COMIC_COVER_ASPECT_RATIO = 2f / 3f

private const val TAG = "HomeScreen"

@Composable
fun HomeScreen(
    navigationViewModel: NavigationViewModel = hiltActivityViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    organizingViewModel: ComicOrganizingViewModel = hiltViewModel(),
    layoutViewModel: HomeLayoutViewModel = hiltViewModel(),
) {
    TimberLogger.logI(TAG, "[Comiqueta][Home] HomeScreen")

    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val viewMode by layoutViewModel.viewMode.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        homeViewModel.reduce(HomeIntent.LoadComics)
    }
    HomeEffects(
        viewModel = homeViewModel,
        navigationViewModel = navigationViewModel,
        snackbarHostState = snackbarHostState
    )

    val comics: LazyPagingItems<Comic> = homeViewModel.comicsFlow.collectAsLazyPagingItems()
    val latestComics: LazyPagingItems<Comic> =
        homeViewModel.latestComicsFlow.collectAsLazyPagingItems()
    val favoriteComics: LazyPagingItems<Comic> =
        homeViewModel.favoriteComicsFlow.collectAsLazyPagingItems()

    LogLoadStates(comics, latestComics, favoriteComics)
    HomeScreenContent(
        state = HomeContentState(
            uiState = uiState.copy(viewMode = viewMode),
            comics = comics,
            latestComics = latestComics,
            favoriteComics = favoriteComics
        ),
        snackbarHostState = snackbarHostState,
        bannerAdUnitId = homeViewModel.bannerAdUnitId,
        onIntent = { intent ->
            when (intent) {
                is HomeIntent.Organize -> organizingViewModel.reduce(intent)
                is HomeIntent.ViewModeChanged -> layoutViewModel.reduce(intent)
                else -> homeViewModel.reduce(intent)
            }
        }
    )
    ComicOrganizing(viewModel = organizingViewModel, categories = uiState.categories)
}
