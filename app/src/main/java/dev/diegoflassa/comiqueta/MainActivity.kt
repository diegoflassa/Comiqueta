package dev.diegoflassa.comiqueta

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import dev.diegoflassa.comiqueta.ads.AdConsent
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var adConsent: AdConsent

    @Inject
    lateinit var sessionRecording: SessionRecording

    @Inject
    lateinit var usageData: UsageData

    @Inject
    lateinit var crashReports: CrashReports

    @Inject
    lateinit var lastScreen: LastScreen

    @Inject
    lateinit var appTheme: AppTheme

    private val navigationViewModel: NavigationViewModel by viewModels()

    /** Whether the screens have been composed in the user's theme, which is what the start screen waits for. */
    private var isThemeDrawn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate: it swaps the splash theme for postSplashScreenTheme.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Held until the user's theme is composed, so the other one never flashes
        splashScreen.setKeepOnScreenCondition { !isThemeDrawn }
        enableEdgeToEdge()
        // The home bottom bar runs to the bottom edge: no system scrim over it on three-button navigation.
        window.isNavigationBarContrastEnforced = false

        // Every creation asks again: UMP's consent update belongs to each session, and its form needs this Activity.
        lifecycleScope.launch { adConsent.gather(this@MainActivity) }
        lifecycleScope.launch { sessionRecording.follow(this@MainActivity) }
        lifecycleScope.launch { usageData.follow() }
        lifecycleScope.launch { crashReports.follow() }
        lifecycleScope.launch { lastScreen.follow() }
        lifecycleScope.launch { appTheme.follow() }

        // Before the first screen is drawn, so Home does not flash by on the way back to a comic.
        lastScreen.restore(savedInstanceState)?.let(navigationViewModel::restore)

        setContent {
            val adConsentState by adConsent.state.collectAsStateWithLifecycle()
            val themeMode by appTheme.mode.collectAsStateWithLifecycle()
            // Nothing is composed before the theme is known: the reader, restored, would set its bar icons too early
            themeMode?.let { mode ->
                val isDarkTheme = mode.isDark(isSystemInDarkTheme())
                // Ahead of the screens, so that the reader's own bar icons, set by its effect, come after these
                DisposableEffect(isDarkTheme) {
                    drawEdgeToEdge(isDarkTheme)
                    onDispose {}
                }
                // The consent gate reaches every ad format and Settings' privacy entry from here alone; anywhere else
                // it stays closed.
                CompositionLocalProvider(
                    LocalAdConsentState provides adConsentState,
                    LocalShowPrivacyOptions provides adConsent::showPrivacyOptionsForm,
                ) {
                    ComiquetaRoot(navigationViewModel = navigationViewModel, darkTheme = isDarkTheme)
                }
                SideEffect { isThemeDrawn = true }
            }
        }
    }

    /** Behind the system bars, whose icons are light over a dark theme and dark over a light one. */
    private fun drawEdgeToEdge(isDarkTheme: Boolean) {
        val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDarkTheme }
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        window.isNavigationBarContrastEnforced = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        lastScreen.save(outState, navigationViewModel.state.value.backStack)
    }
}
