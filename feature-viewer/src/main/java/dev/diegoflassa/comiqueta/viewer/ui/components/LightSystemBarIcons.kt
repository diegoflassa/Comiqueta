package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Light system bar icons for as long as the caller is on screen, for one that is dark whatever the system theme is.
 * The activity's `enableEdgeToEdge()` picks the icons from that theme, so they are put back on the way out.
 */
@Composable
internal fun LightSystemBarIcons() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(window, view) {
        val controller = WindowCompat.getInsetsController(window, view)
        val hadLightStatusBars = controller.isAppearanceLightStatusBars
        val hadLightNavigationBars = controller.isAppearanceLightNavigationBars
        // "Appearance light" is the bar's appearance: false means light icons.
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        onDispose {
            controller.isAppearanceLightStatusBars = hadLightStatusBars
            controller.isAppearanceLightNavigationBars = hadLightNavigationBars
        }
    }
}
