package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.DeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * Deleting a category asks first (KI-TBD #72): its comics lose it for good, and one tap on the bin used to be enough.
 *
 * Runs Compose under Robolectric on the real screen and its real view model.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CategoryDeleteQuestionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val deleteCategory: DeleteCategoryUseCase = mock()
    private val navigation = NavigationViewModel()

    @Before
    fun setUp() {
        val getCategories: GetCategoriesUseCase = mock()
        whenever(getCategories.invoke()).thenReturn(flowOf(listOf(MARVEL, DC)))
        val viewModel = CategoriesViewModel(getCategories, mock(), mock(), deleteCategory, context)
        composeRule.setContent {
            ComiquetaThemeContent { CategoriesScreen(navigationViewModel = navigation, viewModel = viewModel) }
        }
    }

    @Test
    fun `the bin asks about its own category and deletes nothing by itself`() {
        tapBin(row = 1)

        composeRule.onNodeWithTag(CategoriesScreenTestTags.DELETE_DIALOG).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.dialog_delete_category_title, DC.name)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.dialog_delete_category_message)).assertIsDisplayed()
        assertNothingDeleted()
    }

    @Test
    fun `Cancel closes the question and keeps the category`() {
        tapBin(row = 0)

        composeRule.onNodeWithText(context.getString(CoreR.string.common_cancel)).performClick()

        assertNotAsking()
        assertNothingDeleted()
    }

    @Test
    fun `Delete deletes that category once and closes the question`() {
        tapBin(row = 0)

        composeRule.onNodeWithText(context.getString(R.string.action_delete)).performClick()

        assertNotAsking()
        runBlocking { verify(deleteCategory).invoke(MARVEL) }
        verifyNoMoreInteractions(deleteCategory)
    }

    private fun tapBin(row: Int) {
        composeRule.onAllNodesWithTag(CategoriesScreenTestTags.DELETE_BUTTON)[row].performClick()
    }

    private fun assertNotAsking() {
        assertThat(composeRule.onAllNodesWithTag(CategoriesScreenTestTags.DELETE_DIALOG).fetchSemanticsNodes()).isEmpty()
    }

    private fun assertNothingDeleted() = runBlocking {
        composeRule.waitForIdle()
        verify(deleteCategory, never()).invoke(any())
    }

    private companion object {
        val MARVEL = Category(id = 7L, name = "Marvel", createdAt = 1_000L)
        val DC = Category(id = 8L, name = "DC", createdAt = 2_000L)
    }
}
