package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.components.CategoriesContent
import dev.diegoflassa.comiqueta.categories.ui.components.CategoryEditDialog
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/** What the categories screen shows when a name is not saved, and when the list cannot be read. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CategoriesScreenErrorTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `a name that is taken says so under the field, with the name kept`() {
        showDialog(CategoriesUIState(showDialog = true, newCategoryName = " Marvel ", nameError = CategoryNameError.TAKEN))

        composeRule.onNodeWithText(context.getString(R.string.category_name_taken, "Marvel")).assertIsDisplayed()
        composeRule.onNodeWithText(" Marvel ").assertIsDisplayed()
    }

    @Test
    fun `each other refusal has its own words`() {
        val state = mutableStateOf(CategoryNameError.EMPTY)
        composeRule.setContent {
            ComiquetaThemeContent {
                CategoryEditDialog(uiState = CategoriesUIState(showDialog = true, nameError = state.value), onIntent = null)
            }
        }

        listOf(
            CategoryNameError.EMPTY to R.string.category_name_empty,
            CategoryNameError.RESERVED to R.string.category_name_reserved,
            CategoryNameError.NOT_SAVED to R.string.error_saving_category
        ).forEach { (next, words) ->
            composeRule.runOnUiThread { state.value = next }
            composeRule.onNodeWithText(context.getString(words)).assertIsDisplayed()
        }
    }

    @Test
    fun `Cancel is off while the name is being written`() {
        showDialog(CategoriesUIState(showDialog = true, newCategoryName = "Marvel", isSaving = true))

        composeRule.onNodeWithTag(CategoriesScreenTestTags.CANCEL_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun `Retry under a failed load asks for the categories again`() {
        val intents = mutableListOf<CategoriesIntent>()
        composeRule.setContent {
            ComiquetaThemeContent {
                CategoriesContent(uiState = CategoriesUIState(error = "not loaded"), onIntent = { intents += it })
            }
        }

        composeRule.onNodeWithText("not loaded").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(CoreR.string.common_retry)).performClick()

        assertThat(intents).containsExactly(CategoriesIntent.LoadCategories)
    }

    private fun showDialog(state: CategoriesUIState) {
        composeRule.setContent {
            ComiquetaThemeContent { CategoryEditDialog(uiState = state, onIntent = null) }
        }
    }
}
