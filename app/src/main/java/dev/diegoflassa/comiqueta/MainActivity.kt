package dev.diegoflassa.comiqueta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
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

    private val navigationViewModel: NavigationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate: it swaps the splash theme for postSplashScreenTheme.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The home bottom bar runs to the bottom edge: no system scrim over it on three-button navigation.
        window.isNavigationBarContrastEnforced = false

        // Every creation asks again: UMP's consent update belongs to each session, and its form needs this Activity.
        lifecycleScope.launch { adConsent.gather(this@MainActivity) }
        lifecycleScope.launch { sessionRecording.follow(this@MainActivity) }
        lifecycleScope.launch { usageData.follow() }
        lifecycleScope.launch { crashReports.follow() }
        lifecycleScope.launch { lastScreen.follow() }

        // Before the first screen is drawn, so Home does not flash by on the way back to a comic.
        lastScreen.restore(savedInstanceState)?.let(navigationViewModel::restore)

        setContent {
            val adConsentState by adConsent.state.collectAsStateWithLifecycle()
            // The consent gate reaches every ad format and Settings' privacy entry from here alone; anywhere else it
            // stays closed.
            CompositionLocalProvider(
                LocalAdConsentState provides adConsentState,
                LocalShowPrivacyOptions provides adConsent::showPrivacyOptionsForm,
            ) {
                ComiquetaRoot(navigationViewModel = navigationViewModel)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        lastScreen.save(outState, navigationViewModel.state.value.backStack)
    }
}
