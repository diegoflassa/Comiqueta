package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import dev.diegoflassa.comiqueta.ads.BannerAdView
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicsContent
import dev.diegoflassa.comiqueta.home.ui.widgets.EmptyStateContent
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeBottomAppBar
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeTopBar
import dev.diegoflassa.comiqueta.home.ui.widgets.ScanBanner

private const val TAG = "HomeScreenContent"

@Composable
internal fun HomeScreenContent(
    state: HomeContentState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bannerAdUnitId: String? = null,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    val bannerId = shownBannerUnit(bannerAdUnitId)
    // The banner, when there is one, is what sits on the system navigation bar; otherwise the bottom bar does.
    val navigationBarInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag(HomeScreenTestTags.ROOT)
    ) {
        Scaffold(
            modifier = Modifier
                .weight(1f)
                .background(ComiquetaTheme.colorScheme.background)
                .then(if (bannerId != null) Modifier.consumeWindowInsets(navigationBarInsets) else Modifier),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = { HomeTopBar(onIntent = onIntent) },
            bottomBar = {
                HomeBottomAppBar(
                    uiState = state.uiState,
                    onIntent = onIntent
                )
            },
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                HomeBody(state = state, onIntent = onIntent)

                // Overlaid Scan Progress
                ScanBanner(
                    uiState = state.uiState,
                    onIntent = onIntent,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(2f)
                )
            }
        }

        if (bannerId != null) {
            BannerAdView(
                modifier = Modifier
                    .background(ComiquetaTheme.colorScheme.surface)
                    .windowInsetsPadding(navigationBarInsets),
                adUnitId = bannerId
            )
        }
    }
}

/**
 * The banner's ad unit when Home shows a banner: one is set and the consent gate is open. Home asks the gate itself,
 * not only [BannerAdView], because without a banner the bottom bar has to keep the navigation-bar inset.
 */
@Composable
private fun shownBannerUnit(bannerAdUnitId: String?): String? {
    val unit = bannerAdUnitId?.takeIf { it.isNotBlank() }
    val canRequestAds = LocalAdConsentState.current.canRequestAds
    if (unit != null && !canRequestAds) {
        LaunchedEffect(Unit) {
            TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner left out of Home: the consent gate is closed.")
        }
    }
    return unit?.takeIf { canRequestAds }
}

/** Under the bars: the spinner, the invitation to add a folder, or the comics. */
@Composable
private fun HomeBody(state: HomeContentState, onIntent: ((HomeIntent) -> Unit)?) {
    val uiState = state.uiState
    val isEmpty = state.comics.itemCount == 0 &&
        uiState.searchQuery.isBlank() &&
        uiState.selectedCategory == null &&
        uiState.isLoading.not()

    Column(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.testTag(HomeScreenTestTags.LOADING))
                }
            }

            isEmpty -> {
                EmptyStateContent(
                    modifier = Modifier.testTag(HomeScreenTestTags.EMPTY_STATE),
                    tab = uiState.currentBottomNavItem,
                    addFolderInFlight = uiState.isAddFolderInFlight,
                    onIntent = onIntent
                )
            }

            else -> {
                ComicsContent(state = state, onIntent = onIntent)
            }
        }
    }
}
