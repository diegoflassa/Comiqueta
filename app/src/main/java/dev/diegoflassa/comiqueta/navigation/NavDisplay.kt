package dev.diegoflassa.comiqueta.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreen
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreen
import dev.diegoflassa.comiqueta.home.ui.stats.StatisticsScreen
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreen
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreen

private const val TWEEN_DURATION = 300

/**
 * The app's screens over [navigationViewModel]'s back stack: one at a time, except Settings and Categories in a wide
 * window ([rememberSettingsPanes]). [entryProvider] stays at [screenEntries] outside tests.
 */
@Composable
fun NavDisplay(
    modifier: Modifier,
    navigationViewModel: NavigationViewModel,
    entryProvider: (Screen) -> NavEntry<Screen> = screenEntries(navigationViewModel)
) {
    val backstack = navigationViewModel.state.collectAsStateWithLifecycle().value.backStack

    NavDisplay(
        backStack = backstack,
        modifier = modifier,
        sceneStrategies = listOf(rememberSettingsPanes(LocalWindowLayout.current)),
        transitionSpec = {
            fadeIn(tween(TWEEN_DURATION)) togetherWith fadeOut(tween(TWEEN_DURATION))
        },
        entryProvider = entryProvider
    )
}

/** Every screen of the app, keyed by its [Screen]. */
private fun screenEntries(navigationViewModel: NavigationViewModel): (Screen) -> NavEntry<Screen> = entryProvider {
    entry<Screen.Home> {
        HomeScreen(navigationViewModel = navigationViewModel)
    }
    entry<Screen.Settings>(metadata = settingsPane()) {
        SettingsScreen(
            modifier = Modifier.meetingOtherPaneAt(WindowInsetsSides.End),
            navigationViewModel = navigationViewModel
        )
    }
    entry<Screen.Categories>(metadata = categoriesPane()) {
        CategoriesScreen(
            modifier = Modifier.meetingOtherPaneAt(WindowInsetsSides.Start),
            isBesideSettings = isInPane(),
            navigationViewModel = navigationViewModel
        )
    }
    entry<Screen.Viewer> { viewerScreenInstance ->
        val comicPath = viewerScreenInstance.comicPath
        ViewerScreen(
            navigationViewModel = navigationViewModel,
            comicPath = comicPath
        )
    }
    entry<Screen.Statistics> {
        StatisticsScreen(navigationViewModel = navigationViewModel)
    }
}
