package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Home on a phone held sideways (KI-TBD #22). The title bar, the search box, the categories and the bottom bar took the
 * whole 411 dp, and no comic showed before the page was scrolled. Native graphics, so that text has its real height.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w960dp-h411dp-land-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeScreenLandscapeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a whole row of covers shows before anything is scrolled`() {
        show(HomeUIState(viewMode = ViewMode.GRID, categories = CATEGORIES))

        val foot = composeRule.onRoot().getUnclippedBoundsInRoot().bottom
        val first = composeRule.onNodeWithText("Comic 0").assertIsDisplayed().getUnclippedBoundsInRoot()
        val sixth = composeRule.onNodeWithText("Comic 5").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertThat(first.bottom).isAtMost(foot)
        assertThat(sixth.top.value).isWithin(1f).of(first.top.value)
    }

    @Test
    fun `the first comics of a list show before anything is scrolled`() {
        show(HomeUIState(viewMode = ViewMode.LIST, categories = CATEGORIES))

        composeRule.onNodeWithText("Comic 0").assertIsDisplayed()
        composeRule.onNodeWithText("Comic 1").assertIsDisplayed()
    }

    private fun show(uiState: HomeUIState) {
        composeRule.setContent {
            val comics = rememberPreviewLazyPagingItems(COMICS)
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                ComiquetaThemeContent {
                    HomeScreenContent(
                        state = HomeContentState(uiState, comics, none, none),
                        snackbarHostState = remember { SnackbarHostState() },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        val COMICS = List(24) { Comic(filePath = "content://comics/$it.cbz", title = "Comic $it") }
        val CATEGORIES = ImmutableList(listOf(Category(id = 1, name = "Manga", createdAt = 0), Category(id = 2, name = "Marvel", createdAt = 0)))
    }
}
