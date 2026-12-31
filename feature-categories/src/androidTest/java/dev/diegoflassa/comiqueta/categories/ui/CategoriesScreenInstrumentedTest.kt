package dev.diegoflassa.comiqueta.categories.ui

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The categories screen on its own inputs: no Hilt and no ViewModel. */
@RunWith(AndroidJUnit4::class)
class CategoriesScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val targetContext get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val intents = mutableListOf<CategoriesIntent>()

    @Test
    fun loadingWithNoCategoriesShowsTheIndicator() {
        render(CategoriesUIState(isLoading = true))

        composeRule.onNodeWithTag(CategoriesScreenTestTags.LOADING).assertIsDisplayed()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.EMPTY_TEXT).assertDoesNotExist()
    }

    @Test
    fun anErrorShowsItsMessage() {
        render(CategoriesUIState(error = "disk full"))

        composeRule.onNodeWithText("disk full").assertIsDisplayed()
    }

    @Test
    fun noCategoriesShowsTheEmptyText() {
        render(CategoriesUIState())

        composeRule.onNodeWithTag(CategoriesScreenTestTags.ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.EMPTY_TEXT).assertIsDisplayed()
        composeRule.onNodeWithText(targetContext.getString(R.string.no_categories_found)).assertIsDisplayed()
    }

    @Test
    fun everyCategoryHasItsRow() {
        render(TWO_CATEGORIES)

        composeRule.onAllNodesWithTag(CategoriesScreenTestTags.CATEGORY_ITEM).assertCountEquals(2)
    }

    @Test
    fun theAddButtonSendsCategoryAdd() {
        render(TWO_CATEGORIES)

        composeRule.onNodeWithTag(CategoriesScreenTestTags.ADD_FAB).performClick()

        composeRule.runOnIdle { assertEquals(listOf<CategoriesIntent>(CategoriesIntent.CategoryAdd), intents) }
    }

    @Test
    fun editAndDeleteActOnTheRowTapped() {
        render(TWO_CATEGORIES)

        onRowButton(MANGA, CategoriesScreenTestTags.EDIT_BUTTON).performClick()
        onRowButton(COMICS, CategoriesScreenTestTags.DELETE_BUTTON).performClick()

        composeRule.runOnIdle {
            assertEquals(listOf(CategoriesIntent.CategoryEdit(MANGA), CategoriesIntent.CategoryDeleteAsked(COMICS)), intents)
        }
    }

    @Test
    fun theDialogSavesAndCancels() {
        render(CategoriesUIState(showDialog = true, newCategoryName = "Indie"))

        composeRule.onNodeWithTag(CategoriesScreenTestTags.EDIT_DIALOG).assertIsDisplayed()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.SAVE_BUTTON).performClick()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.CANCEL_BUTTON).performClick()

        composeRule.runOnIdle {
            assertEquals(listOf(CategoriesIntent.SaveCategory, CategoriesIntent.DismissDialog), intents)
        }
    }

    @Test
    fun theDeleteQuestionAnswersForItsCategory() {
        render(TWO_CATEGORIES.copy(categoryToDelete = COMICS))

        composeRule.onNodeWithTag(CategoriesScreenTestTags.DELETE_DIALOG).assertIsDisplayed()
        composeRule.onNodeWithText(targetContext.getString(R.string.action_delete)).performClick()
        composeRule.onNodeWithText(targetContext.getString(CoreR.string.common_cancel)).performClick()

        composeRule.runOnIdle {
            assertEquals(listOf(CategoriesIntent.CategoryDelete(COMICS), CategoriesIntent.DeleteDismissed), intents)
        }
    }

    @Test
    fun theBackArrowSendsNavigateBackOnce() {
        render(TWO_CATEGORIES)

        composeRule.onNodeWithTag(CategoriesScreenTestTags.BACK_BUTTON)
            .assertContentDescriptionEquals(targetContext.getString(R.string.action_back))
            .performClick()

        composeRule.runOnIdle { assertEquals(listOf<CategoriesIntent>(CategoriesIntent.NavigateBack), intents) }
    }

    private fun render(uiState: CategoriesUIState) {
        composeRule.setContent {
            ComiquetaThemeContent { CategoriesScreenContent(uiState = uiState, onIntent = { intents += it }) }
        }
    }

    /** Every row has the same two buttons, so one is found through the row that names [category]. */
    private fun onRowButton(category: Category, tag: String) = composeRule.onNode(
        hasTestTag(tag) and hasAnyAncestor(
            hasTestTag(CategoriesScreenTestTags.CATEGORY_ITEM) and hasAnyDescendant(hasText(category.name))
        )
    )

    private companion object {
        val COMICS = Category(id = 7L, name = "Comics", createdAt = 1_000L)
        val MANGA = Category(id = 8L, name = "Manga", createdAt = 2_000L)
        val TWO_CATEGORIES = CategoriesUIState(categories = listOf(COMICS, MANGA))
    }
}
