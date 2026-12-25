package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The library grid takes its column count from the window's width in dp. It used to read the width in pixels as dp,
 * so a phone, 411 dp wide and 1080 px, got the five columns meant for a large tablet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsContentGridTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    @Config(qualifiers = "w411dp-h915dp-420dpi")
    fun `a phone shows three columns`() {
        showAsGrid()

        assertThat(coversInFirstRow()).isEqualTo(3)
    }

    @Test
    @Config(qualifiers = "w700dp-h1000dp-320dpi")
    fun `a small tablet shows four columns`() {
        showAsGrid()

        assertThat(coversInFirstRow()).isEqualTo(4)
    }

    /** The layout is the ViewModel's state, so the tap on the grid button goes through one, as on Home. */
    private fun showAsGrid() {
        var uiState by mutableStateOf(HomeUIState(isLoading = false))
        val comics = List(COMICS) { Comic(filePath = "content://comics/$it.cbz", title = "Comic $it") }
        composeRule.setContent {
            val all = remember { MutableStateFlow(PagingData.from(comics)) }.collectAsLazyPagingItems()
            val none = remember { MutableStateFlow(PagingData.from(emptyList<Comic>())) }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = uiState,
                        comics = all,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    onIntent = { if (it is HomeIntent.ViewModeChanged) uiState = uiState.copy(viewMode = it.viewMode) }
                )
            }
        }
        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_grid_description)).performClick()
        composeRule.waitForIdle()
    }

    /** Covers beside the first one; their tops can differ by a pixel, so a row is what starts above the first's end. */
    private fun coversInFirstRow(): Int {
        val covers = (0 until COMICS).mapNotNull { index ->
            composeRule.onAllNodesWithContentDescription("Comic $index", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .firstOrNull()
                ?.boundsInRoot
        }
        return covers.count { it.top < covers.first().bottom }
    }

    private companion object {
        const val COMICS = 6
    }
}
