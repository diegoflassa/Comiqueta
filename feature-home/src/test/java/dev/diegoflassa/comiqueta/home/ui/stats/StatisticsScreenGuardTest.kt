package dev.diegoflassa.comiqueta.home.ui.stats

import android.content.Context
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetCollectionStatsUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * Leaving Statistics pops one screen per deliberate back (UI_RULES §19): two quick taps on the arrow, or the arrow and
 * the system back together, used to pop two and drop the reader somewhere they never asked for. The screen had no back
 * handler of its own, so the system back went straight to the app's and was never guarded.
 *
 * Runs Compose under Robolectric on a real [NavigationViewModel], three screens deep so that a second pop shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StatisticsScreenGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val back = context.getString(CoreR.string.back_button_desc)
    private val navigation = NavigationViewModel().apply {
        navigateTo(Screen.Settings)
        navigateTo(Screen.Statistics)
    }

    @Test
    fun `two quick taps on the back arrow go back one screen`() {
        composeRule.setContent {
            ComiquetaThemeContent { StatisticsScreen(navigationViewModel = navigation, viewModel = newViewModel()) }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performTouchInput {
            click()
            click()
        }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    fun `the back arrow and the system back inside one window go back one screen`() {
        lateinit var systemBack: OnBackPressedDispatcher
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            // The app's own back, which MainActivity registers before any screen past Home is shown, so the
            // screen's handler is the later one and answers first.
            BackHandler { navigation.goBack() }
            ComiquetaThemeContent { StatisticsScreen(navigationViewModel = navigation, viewModel = newViewModel()) }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performClick()
        composeRule.runOnUiThread { systemBack.onBackPressed() }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    private fun newViewModel() = StatisticsViewModel(
        GetCollectionStatsUseCase(
            mock<IComicsRepository> { on { getCollectionStats() } doReturn flowOf(CollectionStats()) }
        )
    )
}
