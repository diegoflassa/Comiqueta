package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/** The choice of a comic's category: a sheet on a phone, a dialog on a wide window and beside a fold. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class ComicCategoryChoiceTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `on a phone the choice is a sheet headed by the comic`() {
        show(phone)

        composeRule.onNodeWithTag(COMIC_CATEGORY_SHEET_TAG).assertExists()
        composeRule.onNodeWithTag(COMIC_CATEGORY_DIALOG_TAG).assertDoesNotExist()
        composeRule.onNodeWithText("Akira").assert(isHeading())
    }

    @Test
    fun `no category comes first, and only the comic's own is ticked`() {
        show(phone)

        val none = top(context.getString(R.string.home_widgets_no_category))
        assertThat(none).isLessThan(top("Category 1"))
        assertThat(top("Category 1")).isLessThan(top("Category 2"))
        composeRule.onAllNodesWithTag(COMIC_CATEGORY_TICK_TAG, useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNode(
            hasTestTag(COMIC_CATEGORY_TICK_TAG) and hasAnySibling(hasText("Category 2")),
            useUnmergedTree = true
        ).assertExists()
    }

    @Test
    fun `with thirty categories the last can be chosen`() {
        show(phone, count = MANY)
        composeRule.onNodeWithText("Category 30").assertIsNotDisplayed()

        composeRule.onNodeWithText("Category 30").performScrollTo().performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.CategoryChosen(categoryId(MANY))) }
    }

    @Test
    fun `dismissing the sheet drops the choice`() {
        show(phone)

        composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss)).onFirst()
            .performSemanticsAction(SemanticsActions.Dismiss)

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.CategoryChoiceDismissed) }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun `on a wide window the choice is a dialog 560 wide at most`() {
        show(WindowLayout(WidthClass.LARGE, HeightClass.MEDIUM, isLandscape = true))

        composeRule.onNodeWithTag(COMIC_CATEGORY_SHEET_TAG).assertDoesNotExist()
        assertThat(dialogBounds().width.value).isAtMost(560f)
        assertThat(dialogWindow().gravity).isEqualTo(Gravity.CENTER)

        composeRule.onNodeWithText(context.getString(R.string.home_widgets_close)).performClick()
        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.CategoryChoiceDismissed) }
    }

    /** 673 dp at twice the density, with the hinge down the middle. */
    @Test
    @Config(qualifiers = "w673dp-h841dp-xhdpi")
    fun `beside an upright hinge the dialog keeps to the start side`() {
        val hinge = IntRect(left = 673, top = 0, right = 673, bottom = 1682)

        show(WindowLayout(WidthClass.MEDIUM, HeightClass.MEDIUM, isLandscape = false, fold = Fold.Book(hinge)))

        composeRule.onNodeWithTag(COMIC_CATEGORY_SHEET_TAG).assertDoesNotExist()
        assertThat(dialogWindow().gravity).isEqualTo(Gravity.START or Gravity.CENTER_VERTICAL)
        // Its margin and its width together end before the hinge
        val end = dialogWindow().x / 2f + dialogBounds().width.value
        assertThat(end).isAtMost(673 / 2f)
    }

    @Test
    @Config(qualifiers = "w673dp-h841dp-xhdpi")
    fun `above a level hinge the dialog keeps to the top and still reaches every category`() {
        val hinge = IntRect(left = 0, top = 841, right = 1346, bottom = 841)

        show(
            WindowLayout(WidthClass.MEDIUM, HeightClass.MEDIUM, isLandscape = false, fold = Fold.Tabletop(hinge)),
            count = MANY
        )

        assertThat(dialogWindow().gravity).isEqualTo(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        val end = dialogWindow().y / 2f + dialogBounds().height.value
        assertThat(end).isAtMost(841 / 2f)
        composeRule.onNodeWithText("Category 30").performScrollTo().performClick()
        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.CategoryChosen(categoryId(MANY))) }
    }

    private fun top(text: String) = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot().top.value

    private fun dialogBounds() = composeRule.onNodeWithTag(COMIC_CATEGORY_DIALOG_TAG).getUnclippedBoundsInRoot()

    private fun dialogWindow(): WindowManager.LayoutParams {
        composeRule.waitForIdle()
        return checkNotNull(ShadowDialog.getLatestDialog().window).attributes
    }

    private fun categoryId(number: Int) = number + 1L

    private fun show(windowLayout: WindowLayout, count: Int = 3) {
        val categories = listOf(Category(Category.ALL_ID, Category.ALL_NAME, 0)) +
            (1..count).map { Category(categoryId(it), "Category $it", 0) }
        val akira = Comic(filePath = "content://lib/akira", title = "Akira", categoryId = categoryId(2))
        composeRule.setContent {
            ComiquetaThemeContent {
                ComicCategoryDialog(akira, categories, onIntent = { intents += it }, windowLayout = windowLayout)
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val MANY = 30
        val phone = WindowLayout(WidthClass.COMPACT, HeightClass.MEDIUM, isLandscape = false)
    }
}
