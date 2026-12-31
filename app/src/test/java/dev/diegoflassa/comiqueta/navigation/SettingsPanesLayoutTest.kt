package dev.diegoflassa.comiqueta.navigation

import android.app.Application
import android.view.View
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.ComiquetaRoot
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Where the two panes stand - by the window's width, at a hinge, clear of the system bars - and what stays when the
 * window changes without the Activity being recreated. The app's [NavDisplay] with stand-ins for the two screens. One
 * dp is one pixel here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class SettingsPanesLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val navigation = NavigationViewModel().apply {
        navigateTo(Screen.Settings)
        navigateToCategories()
    }
    private var layout by mutableStateOf(windowOf(WidthClass.EXPANDED))
    private lateinit var systemBack: OnBackPressedDispatcher
    private lateinit var view: View

    @Test
    @Config(qualifiers = "w840dp-h700dp")
    fun `from 840 dp Settings is 360 dp wide and Categories has the rest`() {
        show()

        assertThat(bounds(SETTINGS)).isEqualTo(DpRect(0.dp, 0.dp, 360.dp, 700.dp))
        assertThat(bounds(CATEGORIES)).isEqualTo(DpRect(360.dp, 0.dp, 840.dp, 700.dp))
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp")
    fun `from 1200 dp Settings is 420 dp wide`() {
        layout = windowOf(WidthClass.LARGE)
        show()

        assertThat(bounds(SETTINGS).width).isEqualTo(420.dp)
        assertThat(bounds(CATEGORIES).left).isEqualTo(420.dp)
    }

    @Test
    @Config(qualifiers = "w1600dp-h900dp")
    fun `from 1600 dp Settings is 480 dp wide, and there are still two panes`() {
        layout = windowOf(WidthClass.EXTRA_LARGE)
        show()

        assertThat(bounds(SETTINGS)).isEqualTo(DpRect(0.dp, 0.dp, 480.dp, 900.dp))
        assertThat(bounds(CATEGORIES)).isEqualTo(DpRect(480.dp, 0.dp, 1600.dp, 900.dp))
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `the panes meet at a hinge and keep off it`() {
        layout = windowOf(WidthClass.EXPANDED, Fold.Book(IntRect(440, 0, 460, 700)))
        show()

        assertThat(bounds(SETTINGS)).isEqualTo(DpRect(0.dp, 0.dp, 440.dp, 700.dp))
        assertThat(bounds(CATEGORIES)).isEqualTo(DpRect(460.dp, 0.dp, 900.dp, 700.dp))
    }

    @Test
    @Config(qualifiers = "w700dp-h700dp")
    fun `a hinge alone does not make two panes`() {
        layout = windowOf(WidthClass.MEDIUM, Fold.Book(IntRect(350, 0, 350, 700)))
        show()

        composeRule.onNodeWithTag(SETTINGS).assertDoesNotExist()
        assertThat(bounds(CATEGORIES).width).isEqualTo(700.dp)
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `each pane keeps clear of what is at its own edge of the window, not at the other's`() {
        show()

        composeRule.runOnUiThread {
            ViewCompat.dispatchApplyWindowInsets(
                view,
                WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(CAMERA, 0, 0, 0))
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, BUTTONS, 0))
                    .build()
            )
        }
        composeRule.waitForIdle()

        assertThat(bounds(SETTINGS_TEXT).left).isEqualTo(CAMERA.dp)
        assertThat(bounds(SETTINGS_TEXT).right).isEqualTo(360.dp)
        assertThat(bounds(CATEGORIES_TEXT).left).isEqualTo(360.dp)
        assertThat(bounds(CATEGORIES_TEXT).right).isEqualTo((900 - BUTTONS).dp)
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `a window that narrows and widens again keeps both screens as they were`() {
        show()
        val first = visits.toMap()

        layout = windowOf(WidthClass.MEDIUM)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SETTINGS).assertDoesNotExist()
        assertThat(bounds(CATEGORIES).width).isEqualTo(900.dp)

        layout = windowOf(WidthClass.EXPANDED)
        composeRule.waitForIdle()

        assertThat(bounds(SETTINGS).width).isEqualTo(360.dp)
        assertThat(visits).isEqualTo(first)
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `in a window that has just widened, two quick system backs leave one screen`() {
        layout = windowOf(WidthClass.MEDIUM)
        show()
        layout = windowOf(WidthClass.EXPANDED)
        composeRule.waitForIdle()

        backTwice()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `Categories opened after Settings alone widened leaves by one back of two`() {
        navigation.goBack()
        layout = windowOf(WidthClass.MEDIUM)
        show()
        layout = windowOf(WidthClass.EXPANDED)
        composeRule.waitForIdle()
        composeRule.runOnUiThread { navigation.navigateToCategories() }
        composeRule.waitForIdle()

        backTwice()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    private fun backTwice() {
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnUiThread {
            systemBack.onBackPressed()
            systemBack.onBackPressed()
        }
    }

    private fun show() {
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            view = LocalView.current
            ComiquetaRoot(navigationViewModel = navigation) {
                CompositionLocalProvider(LocalWindowLayout provides layout) {
                    NavDisplay(modifier = Modifier, navigationViewModel = navigation, entryProvider = standIns())
                }
            }
        }
        composeRule.waitForIdle()
    }

    /** The marks and the insets of the real entries, on screens that need no view model. */
    private fun standIns(): (Screen) -> NavEntry<Screen> = entryProvider {
        entry<Screen.Home> { Text("Home") }
        entry<Screen.Settings>(metadata = settingsPane()) {
            StandIn(SETTINGS, Modifier.meetingOtherPaneAt(WindowInsetsSides.End), hasBack = true)
        }
        entry<Screen.Categories>(metadata = categoriesPane()) {
            StandIn(CATEGORIES, Modifier.meetingOtherPaneAt(WindowInsetsSides.Start), hasBack = !isInPane())
        }
    }

    /** Which visit to each screen this is: a screen kept as it was is still on its first. */
    private val visits = mutableMapOf<String, Int>()
    private var nextVisit = 0

    @Composable
    private fun StandIn(name: String, modifier: Modifier, hasBack: Boolean) {
        val backGuard = rememberBounceGuard("[Comiqueta][Test] $name back")
        BackHandler(enabled = hasBack) { backGuard.run { navigation.goBack() } }
        visits[name] = rememberSaveable { nextVisit++ }
        Scaffold(modifier.testTag(name)) { padding ->
            Text(
                name,
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .testTag("$name text")
            )
        }
    }

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private companion object {
        const val SETTINGS = "Settings"
        const val CATEGORIES = "Categories"
        const val SETTINGS_TEXT = "Settings text"
        const val CATEGORIES_TEXT = "Categories text"
        const val CAMERA = 40
        const val BUTTONS = 48

        fun windowOf(width: WidthClass, fold: Fold = Fold.None) =
            WindowLayout(width, HeightClass.MEDIUM, isLandscape = true, fold = fold)
    }
}
