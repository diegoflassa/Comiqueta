package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import android.net.Uri
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.BOUNCE_WINDOW_MILLIS
import dev.diegoflassa.comiqueta.viewer.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * The viewer's controls fire once per deliberate activation (UI_RULES §19). Back is the one that costs the reader most:
 * a double tap on the arrow, or the arrow and the system back together, would pop two screens and drop them somewhere
 * they never asked for. Both share one guard, the arrow is off while it is locked, and the window lapsing lets the next
 * back through. "Set as cover" is guarded in the view model, and its menu item reads the write's phase.
 *
 * Runs Compose under Robolectric on a real [NavigationViewModel], three screens deep so that a second pop shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerScreenGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val back = context.getString(R.string.back_icon_description)

    private val navigation = NavigationViewModel().apply {
        navigateToCategories()
        navigateToViewer(Uri.parse(PATH))
    }

    private val intents = mutableListOf<ViewerIntent>()

    @Test
    fun `two quick taps on the back arrow go back one screen`() {
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performTouchInput {
            click()
            click()
        }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `the back arrow is off while its guard is locked, and goes back again once the window lapses`() {
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithContentDescription(back).assertIsNotEnabled()

        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MILLIS * 2)
        composeRule.onNodeWithContentDescription(back).assertIsEnabled().performClick()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home)
    }

    @Test
    fun `the back arrow and the system back inside one window go back one screen`() {
        lateinit var systemBack: OnBackPressedDispatcher
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            ComiquetaThemeContent {
                ViewerScreenContent(navigationViewModel = navigation, uiState = SHOWN, onIntent = { intents += it })
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performClick()
        composeRule.runOnUiThread { systemBack.onBackPressed() }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `set as cover is off while a cover is being written`() {
        show(SHOWN.copy(isSettingCover = true))

        composeRule.onNodeWithContentDescription(context.getString(CoreR.string.common_more_options)).performClick()

        composeRule.onNodeWithText(context.getString(R.string.set_as_cover)).assertIsNotEnabled()
    }

    @Test
    fun `set as cover asks for one cover when no write is running`() {
        show()

        composeRule.onNodeWithContentDescription(context.getString(CoreR.string.common_more_options)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.set_as_cover)).assertIsEnabled().performClick()

        assertThat(intents.filterIsInstance<ViewerIntent.SetAsCover>()).hasSize(1)
    }

    private fun show(state: ViewerUIState = SHOWN) {
        composeRule.setContent {
            ComiquetaThemeContent {
                ViewerScreenContent(navigationViewModel = navigation, uiState = state, onIntent = { intents += it })
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"

        /** The bars on screen and no comic decoded, so nothing but the controls asks for anything. */
        val SHOWN = ViewerUIState(comicTitle = "Akira", isUiVisible = true)
    }
}
