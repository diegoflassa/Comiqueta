package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import dev.diegoflassa.comiqueta.ads.BannerAdView
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicsContent
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeBottomAppBar
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeNavigationRail
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeTopBar
import dev.diegoflassa.comiqueta.home.ui.widgets.ScanBanner

private const val TAG = "HomeScreenContent"

/**
 * Home as the window asks for it: a window wider than tall has the rail on its side and one row on top, any other the
 * title bar and the bottom bar. The banner is at the foot of the page in both, and a scan's strip stands on the foot of
 * the page, above the bar when there is one, so that it takes room of its own instead of covering the page.
 */
@Composable
internal fun HomeScreenContent(
    state: HomeContentState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bannerAdUnitId: String? = null,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    val bannerId = shownBannerUnit(bannerAdUnitId)
    val windowLayout = LocalWindowLayout.current
    val isLandscape = windowLayout.isLandscape
    // The banner, when there is one, is what sits on the system navigation bar; otherwise the page or its bar does.
    val pageInsets = ScaffoldDefaults.contentWindowInsets
    // One Row in every window, with or without the rail: what the page keeps is saved under its place in here, and
    // turning the phone has to find it again.
    Row(
        modifier = modifier
            .fillMaxSize()
            .testTag(HomeScreenTestTags.ROOT)
    ) {
        if (isLandscape) HomeNavigationRail(uiState = state.uiState, onIntent = onIntent)
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics { isTraversalGroup = true }
                // The rail already keeps clear of what is on its side
                .then(if (isLandscape) Modifier.consumeWindowInsets(NavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)) else Modifier)
        ) {
            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .background(ComiquetaTheme.colorScheme.background)
                    .then(if (bannerId != null) Modifier.consumeWindowInsets(pageInsets.only(WindowInsetsSides.Bottom)) else Modifier),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = { HomeTopBar(searchField = state.uiState.searchField, windowLayout = windowLayout, onIntent = onIntent) },
                bottomBar = {
                    if (isLandscape) {
                        // Nothing is below the strip here, so it clears the system bars itself
                        ScanBanner(
                            uiState = state.uiState,
                            onIntent = onIntent,
                            modifier = Modifier.windowInsetsPadding(pageInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
                            windowLayout = windowLayout
                        )
                    } else {
                        Column {
                            ScanBanner(uiState = state.uiState, onIntent = onIntent, windowLayout = windowLayout)
                            HomeBottomAppBar(uiState = state.uiState, onIntent = onIntent)
                        }
                    }
                },
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    ComicsContent(state = state, windowLayout = windowLayout, onIntent = onIntent)
                }
            }

            if (bannerId != null) {
                BannerAdView(
                    modifier = Modifier
                        .background(ComiquetaTheme.colorScheme.surfaceContainerHighest)
                        .windowInsetsPadding(pageInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
                    adUnitId = bannerId
                )
            }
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
