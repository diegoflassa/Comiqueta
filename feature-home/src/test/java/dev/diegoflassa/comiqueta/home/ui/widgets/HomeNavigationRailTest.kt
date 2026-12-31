package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenContent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CAMERA_PX = 48
private const val NAVIGATION_BAR_PX = 126

/** Home on its side, controls first: what the rail holds, and the one row that holds the title, the search and the actions. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w960dp-h411dp-land-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeNavigationRailTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `each destination opens its tab once, however quickly it is tapped twice`() {
        show()
        composeRule.mainClock.autoAdvance = false

        HomeDestination.entries.forEach { destination ->
            composeRule.onNodeWithTag(destination.testTag).performTouchInput {
                click()
                click()
            }
        }

        assertThat(intents).containsExactly(
            HomeIntent.ShowAllComics,
            HomeIntent.ShowReadComics,
            HomeIntent.ShowNewComics,
            HomeIntent.ShowFavoriteComics
        ).inOrder()
    }

    @Test
    fun `the button at the head adds a folder`() {
        show()

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.ACTION).performClick()

        assertThat(intents).containsExactly(HomeIntent.AddFolderClicked)
    }

    @Test
    fun `the button does nothing while a folder is being added`() {
        show(HomeUIState(isAddFolderInFlight = true))

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.ACTION).performClick()

        assertThat(intents).isEmpty()
    }

    @Test
    fun `the rail says which tab is open, and each name once`() {
        show(HomeUIState(currentBottomNavItem = BottomNavItems.READ))

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.READ)
            .assertIsSelected()
            .assertTextEquals(context.getString(R.string.bottom_nav_read))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.HOME).assertIsNotSelected()
    }

    /** A screen reader goes from one group to the next, and never back and forth between the rail and the page. */
    @Test
    fun `the whole rail is read before the page`() {
        show()

        val (rail, page) = composeRule.onNodeWithTag(HomeScreenTestTags.ROOT).fetchSemanticsNode().children

        assertThat(rail.config.getOrNull(SemanticsProperties.TestTag)).isEqualTo(HomeScreenTestTags.NAVIGATION_RAIL)
        assertThat(rail.children.single().isGroup()).isTrue()
        assertThat(page.isGroup()).isTrue()
        assertThat(rail.boundsInRoot.right).isAtMost(page.boundsInRoot.left)
    }

    @Test
    @Config(qualifiers = "w640dp-h280dp-land-xhdpi")
    fun `in a short window the destinations scroll and the button stays`() {
        show()

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.FAVORITES).performScrollTo().assertIsDisplayed().performClick()

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.ACTION).assertIsDisplayed()
        assertThat(intents).containsExactly(HomeIntent.ShowFavoriteComics)
    }

    @Test
    fun `at twice the font size every name is whole and can be reached`() {
        RuntimeEnvironment.setFontScale(2f)
        show()

        HomeDestination.entries.forEach { destination ->
            composeRule.onNodeWithTag(destination.testTag).performScrollTo().assertIsDisplayed()
            val lines = mutableListOf<TextLayoutResult>()
            composeRule.onNodeWithTag(destination.testTag).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertThat(it(lines)).isTrue() }
            assertThat(lines.single().lineCount).isEqualTo(1)
            assertThat(lines.single().didOverflowHeight).isFalse()
        }
    }

    @Test
    fun `the rail keeps clear of a camera on its side, and the page of the navigation bar on the other`() {
        show()
        composeRule.runOnUiThread {
            val content = composeRule.activity.findViewById<ViewGroup>(android.R.id.content)
            ViewCompat.dispatchApplyWindowInsets(
                content.getChildAt(0),
                WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(CAMERA_PX, 0, 0, 0))
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, NAVIGATION_BAR_PX, 0))
                    .build()
            )
        }
        composeRule.waitForIdle()

        val window = bounds(HomeScreenTestTags.ROOT)
        val rail = bounds(HomeScreenTestTags.NAVIGATION_RAIL)
        val margin = 24 * composeRule.density.density
        val title = composeRule.onNodeWithText(context.getString(R.string.app_name)).fetchSemanticsNode().boundsInRoot
        assertThat(rail.left).isEqualTo(0f)
        assertThat(bounds(HomeBottomAppBarTestTags.HOME).left).isAtLeast(CAMERA_PX.toFloat())
        // The margin alone: the camera is the rail's to keep clear of, and it is not counted twice
        assertThat(title.left - rail.right).isWithin(1f).of(margin)
        assertThat(bounds(HomeScreenTestTags.SETTINGS_BUTTON).right).isAtMost(window.right - NAVIGATION_BAR_PX)
    }

    @Test
    fun `the title, the search box and the actions share one row`() {
        show()

        val search = composeRule.onNode(hasSetTextAction()).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val title = composeRule.onNodeWithText(context.getString(R.string.app_name)).fetchSemanticsNode().boundsInRoot
        val statistics = bounds(HomeScreenTestTags.STATISTICS_BUTTON)
        assertThat(title.right).isAtMost(search.left)
        assertThat(search.right).isAtMost(statistics.left)
        assertThat(title.center.y).isWithin(2f).of(search.center.y)
        assertThat(statistics.center.y).isWithin(2f).of(search.center.y)
    }

    @Test
    fun `the search box on top writes to the search state the ViewModel watches`() {
        val uiState = HomeUIState()
        show(uiState)

        composeRule.onNode(hasSetTextAction()).performTextInput("Hellboy")

        assertThat(uiState.searchField.text.toString()).isEqualTo("Hellboy")
    }

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun SemanticsNode.isGroup() = config.getOrNull(SemanticsProperties.IsTraversalGroup) == true

    private fun show(uiState: HomeUIState = HomeUIState()) {
        composeRule.setContent {
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                ComiquetaThemeContent {
                    HomeScreenContent(
                        state = HomeContentState(uiState, none, none, none),
                        snackbarHostState = remember { SnackbarHostState() },
                        onIntent = { intents += it }
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
