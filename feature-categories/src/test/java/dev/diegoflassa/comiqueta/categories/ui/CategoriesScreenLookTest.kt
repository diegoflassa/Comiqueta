package dev.diegoflassa.comiqueta.categories.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.Density
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The last row's buttons stay reachable above the round button, at the usual text size and at twice it, and that button
 * has the colours of Home's. Real text widths and pixels are needed for that, hence native graphics; what opens a dialog
 * is in [CategoriesScreenActionsTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CategoriesScreenLookTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the last row's buttons stand above the round button`() {
        val intents = mutableListOf<CategoriesIntent>()
        showContent(many(), intents)

        assertLastRowIsReachable()
        composeRule.onNodeWithText("Category $LAST").assertIsDisplayed()
    }

    @Test
    fun `at twice the text size a long name leaves its buttons reachable`() {
        val intents = mutableListOf<CategoriesIntent>()
        val long = "Independent superhero comics of the nineteen nineties and after"
        showContent(many(last = long), intents, fontScale = 2f)

        assertLastRowIsReachable()
        composeRule.onAllNodesWithTag(CategoriesScreenTestTags.DELETE_BUTTON)[lastShown()].performClick()

        assertThat((intents.single() as CategoriesIntent.CategoryDeleteAsked).category.name).isEqualTo(long)
    }

    @Test
    fun `the round button is filled with the colour of Home's`() {
        var primary = Color.Unspecified
        composeRule.setContent {
            ComiquetaThemeContent {
                primary = ComiquetaTheme.colorScheme.primary
                CategoriesScreenContent(uiState = many(), onIntent = {})
            }
        }

        val map = composeRule.onNodeWithTag(CategoriesScreenTestTags.ADD_FAB).captureToImage().toPixelMap()

        // Above the icon, where only the button's own fill is drawn
        assertThat(map[map.width / 2, ABOVE_THE_ICON].toArgb()).isEqualTo(primary.toArgb())
    }

    private fun many(last: String = "Category $LAST") = CategoriesUIState(
        categories = (0..LAST).map { Category(id = it.toLong(), name = if (it == LAST) last else "Category $it", createdAt = 0) }
    )

    private fun showContent(state: CategoriesUIState, intents: MutableList<CategoriesIntent>, fontScale: Float = 1f) {
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                ComiquetaThemeContent { CategoriesScreenContent(uiState = state, onIntent = { intents += it }) }
            }
        }
    }

    private fun lastShown() =
        composeRule.onAllNodesWithTag(CategoriesScreenTestTags.DELETE_BUTTON).fetchSemanticsNodes().lastIndex

    /** Scrolled to its end, the list leaves the last row's buttons clear of the round button. */
    private fun assertLastRowIsReachable() {
        composeRule.onNodeWithTag(CategoriesScreenTestTags.LIST).performScrollToIndex(LAST)
        val button = composeRule.onAllNodesWithTag(CategoriesScreenTestTags.DELETE_BUTTON)[lastShown()]
            .getUnclippedBoundsInRoot()
        val roundButton = composeRule.onNodeWithTag(CategoriesScreenTestTags.ADD_FAB).getUnclippedBoundsInRoot()
        assertThat(button.bottom.value).isAtMost(roundButton.top.value)
    }

    private companion object {
        const val LAST = 29
        const val ABOVE_THE_ICON = 8
    }
}
