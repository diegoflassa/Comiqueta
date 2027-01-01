package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.AddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * What can be done from the categories screen: create the first one from an empty list, save once from the keyboard or
 * the button, be told that it was saved, and try a failed load again. Not under native graphics, where Robolectric
 * never comes to rest on a dialog that holds a text field.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CategoriesScreenActionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val addCategory: AddCategoryUseCase = mock()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    @Before
    fun setUp() {
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
    }

    @After
    fun tearDown() = crashlytics.close()

    @Test
    fun `an empty list offers to create the first category`() {
        showScreen(flowOf(emptyList()))

        composeRule.onNodeWithText(context.getString(R.string.create_category)).performClick()

        composeRule.onNodeWithTag(CategoriesScreenTestTags.EDIT_DIALOG).assertIsDisplayed()
    }

    @Test
    fun `Done on the keyboard and then Save write the category once`() {
        whenever { addCategory.invoke(any()) }.doSuspendableAnswer { awaitCancellation() }
        showScreen(flowOf(emptyList()))
        openAddDialog()
        composeRule.onNode(hasSetTextAction()).performTextInput("Manga")

        composeRule.onNode(hasSetTextAction()).performImeAction()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.SAVE_BUTTON).performClick()
        composeRule.waitForIdle()

        runBlocking { verify(addCategory, times(1)).invoke("Manga") }
    }

    @Test
    fun `Done with no name writes nothing`() {
        showScreen(flowOf(emptyList()))
        openAddDialog()

        composeRule.onNode(hasSetTextAction()).performImeAction()
        composeRule.waitForIdle()

        runBlocking { verify(addCategory, never()).invoke(any()) }
    }

    @Test
    fun `a saved category is told in a snackbar`() {
        showScreen(flowOf(emptyList()))
        openAddDialog()
        composeRule.onNode(hasSetTextAction()).performTextInput("Manga")

        composeRule.onNode(hasSetTextAction()).performImeAction()

        composeRule.onNodeWithText(context.getString(R.string.category_added, "Manga")).assertIsDisplayed()
    }

    @Test
    fun `Retry after a failed load shows the list`() {
        var reads = 0
        showScreen(
            flow {
                if (reads++ == 0) error("disk")
                emit(listOf(Category(id = 1, name = "Comics", createdAt = 0)))
            }
        )

        composeRule.onNodeWithText(context.getString(CoreR.string.common_retry)).performClick()

        composeRule.onNodeWithText("Comics").assertIsDisplayed()
    }

    private fun showScreen(categories: Flow<List<Category>>) {
        val getCategories: GetCategoriesUseCase = mock()
        whenever(getCategories.invoke()).thenReturn(categories)
        val viewModel = CategoriesViewModel(getCategories, addCategory, mock(), mock(), context)
        val navigation = NavigationViewModel()
        composeRule.setContent {
            ComiquetaThemeContent { CategoriesScreen(navigationViewModel = navigation, viewModel = viewModel) }
        }
    }

    private fun openAddDialog() {
        composeRule.onNodeWithTag(CategoriesScreenTestTags.ADD_FAB).performClick()
    }
}
