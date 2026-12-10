package dev.diegoflassa.comiqueta.home.ui.home

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home's top bar and scan banner fire once per deliberate activation (UI_RULES §19): Statistics and Settings each open
 * once, so a double tap never stacks the same screen twice, and the scan banner minimises once rather than folding and
 * unfolding again.
 *
 * Runs Compose under Robolectric on the stateless screen; the intents it sends are recorded rather than handled.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `two quick taps on Statistics open it once`() {
        show()

        doubleTap(context.getString(R.string.statistics_title))

        assertThat(intents).containsExactly(HomeIntent.NavigateTo(Screen.Statistics))
    }

    @Test
    fun `two quick taps on Settings open it once`() {
        show()

        doubleTap(context.getString(R.string.top_bar_settings_icon_desc))

        assertThat(intents).containsExactly(HomeIntent.NavigateTo(Screen.Settings))
    }

    @Test
    fun `two quick taps on the scan banner minimise it once`() {
        show(HomeUIState(isScanningFolders = true))

        doubleTap(context.getString(R.string.minimize_progress))

        assertThat(intents.filterIsInstance<HomeIntent.ToggleScanProgressMinimization>()).hasSize(1)
    }

    private fun show(state: HomeUIState = HomeUIState()) {
        composeRule.setContent {
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            ComiquetaThemeContent {
                HomeScreenContent(
                    comics = none,
                    latestComics = none,
                    favoriteComics = none,
                    uiState = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = { intents += it }
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun doubleTap(contentDescription: String) {
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithContentDescription(contentDescription).performTouchInput {
            click()
            click()
        }
    }
}
