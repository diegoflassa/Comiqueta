package dev.diegoflassa.comiqueta

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.navigation.NavDisplay

/**
 * The app's root: the screens, over the app's own back.
 *
 * The app's back answers only on a screen with no back of its own - Home reached again - and is off on the first
 * screen, so the system back there leaves the app, with the predictive back-to-home animation. Every other screen's
 * guarded handler answers before it, also on the screen composed in the first frame after the Activity is recreated
 * (`ComiquetaRootBackTest`). [display] is the screens; MainActivity leaves it at the app's [NavDisplay], and a test
 * hands in its own entries.
 */
@Composable
internal fun ComiquetaRoot(
    navigationViewModel: NavigationViewModel,
    darkTheme: Boolean = isSystemInDarkTheme(),
    display: @Composable () -> Unit = { NavDisplay(modifier = Modifier, navigationViewModel = navigationViewModel) }
) {
    val canGoBack = navigationViewModel.state.collectAsStateWithLifecycle().value.backStack.size > 1
    ComiquetaThemeContent(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ComiquetaTheme.colorScheme.background
        ) {
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                display()
            }
        }

        BackHandler(enabled = canGoBack) {
            navigationViewModel.goBack()
        }
    }
}
