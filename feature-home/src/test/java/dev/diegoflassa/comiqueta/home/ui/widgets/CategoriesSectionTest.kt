package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.home.ImmutableList
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The category chips, with more categories than a phone is wide and names longer than a chip. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CategoriesSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val all = Category(Category.ALL_ID, Category.ALL_NAME, 0L)
    private val categories = listOf(all) + (2L..21L).map { Category(it, "$it, a category with a very long name", 0L) }
    private var selected by mutableStateOf<Category?>(null)

    @Test
    fun `every category is reached and chosen, one at a time`() {
        show()

        for (category in categories.drop(1)) {
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(category.name))
            composeRule.onNodeWithText(category.name).performClick()

            composeRule.onNodeWithText(category.name).assertIsSelected()
            composeRule.onAllNodes(isSelected()).assertCountEquals(1)
            assertThat(selected).isEqualTo(category)
        }
    }

    @Test
    fun `All stands first and is the choice while no category is picked`() {
        show()

        composeRule.onNodeWithText(context.getString(CoreR.string.all))
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun `the chosen chip is scrolled into view`() {
        selected = categories.last()

        show()

        composeRule.onNodeWithText(categories.last().name).assertIsDisplayed()
    }

    @Test
    fun `a long name is cut at 200 dp on screen and read whole`() {
        show()

        val label = composeRule.onNodeWithText(categories[1].name, useUnmergedTree = true).getUnclippedBoundsInRoot()

        assertThat((label.right - label.left).value).isAtMost(200f)
    }

    private fun show() {
        composeRule.setContent {
            ComiquetaThemeContent {
                CategoriesSection(ImmutableList(categories), selected, onCategoryClicked = { selected = it })
            }
        }
    }
}
