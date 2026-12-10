package dev.diegoflassa.comiqueta

import android.app.Application
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.navigation.NavDisplay
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The app's own back answers only where no screen has one of its own (UI_RULES §19, KI-09).
 *
 * Every screen past Home holds its back behind a guard, so two quick system backs pop one screen - which holds only
 * while the screen's handler answers before the app's. A screen navigated to after start-up registers after the app's;
 * these tests cover the other case, the screen composed in the first frame after the Activity is recreated - a
 * rotation, a theme or a locale change - by composing the root over a back stack that already exists. Home has no back
 * of its own, so the app's answers there and goes back one screen when Home is not the first; on the first screen the
 * app's is off, so the system back leaves the app.
 *
 * Runs Compose under Robolectric on the real root and the app's [NavDisplay], with stand-in screens shaped like the
 * real ones: a guarded `BackHandler` past Home, none on Home.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class ComiquetaRootBackTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `after the Activity is recreated, two quick system backs pop one screen`() {
        val navigation = NavigationViewModel().apply {
            navigateToCategories()
            navigateTo(Screen.Settings)
        }
        val systemBack = show(navigation)
        composeRule.mainClock.autoAdvance = false

        composeRule.runOnUiThread {
            systemBack.onBackPressed()
            systemBack.onBackPressed()
        }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `back on a screen with no handler of its own goes back one screen`() {
        val navigation = NavigationViewModel().apply {
            navigateTo(Screen.Settings)
            goToHome()
        }
        val systemBack = show(navigation)

        composeRule.runOnUiThread { systemBack.onBackPressed() }
        composeRule.waitForIdle()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
        composeRule.onNodeWithText(SETTINGS).assertExists()
    }

    @Test
    fun `back on the first screen is left to the system, which leaves the app`() {
        val systemBack = show(NavigationViewModel())

        assertThat(systemBack.hasEnabledCallbacks()).isFalse()
    }

    private fun show(navigation: NavigationViewModel): OnBackPressedDispatcher {
        lateinit var systemBack: OnBackPressedDispatcher
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            ComiquetaRoot(navigationViewModel = navigation) {
                NavDisplay(modifier = Modifier, navigationViewModel = navigation, entryProvider = standIns(navigation))
            }
        }
        composeRule.waitForIdle()
        return systemBack
    }

    private fun standIns(navigation: NavigationViewModel): (Screen) -> NavEntry<Screen> = entryProvider {
        entry<Screen.Home> { Text(HOME) }
        entry<Screen.Settings> { GuardedScreen(SETTINGS, navigation) }
        entry<Screen.Categories> { GuardedScreen(CATEGORIES, navigation) }
    }

    private companion object {
        const val HOME = "Home"
        const val SETTINGS = "Settings"
        const val CATEGORIES = "Categories"
    }
}

/** Shaped like Settings, Categories, Statistics and the viewer: its back sits behind a guard (UI_RULES §19). */
@Composable
private fun GuardedScreen(name: String, navigation: NavigationViewModel) {
    val backGuard = rememberBounceGuard("[Comiqueta][Test] $name back")
    BackHandler { backGuard.run { navigation.goBack() } }
    Text(name)
}
