package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.components.CategoriesContent
import dev.diegoflassa.comiqueta.categories.ui.components.CategoryEditDialog
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.AddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.DeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.UpdateCategoryUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The categories screen's controls fire once per deliberate activation (UI_RULES §19). Back pops one screen whether
 * the arrow is tapped twice or the arrow and the system back land together - it used to have no back handler of its
 * own, so the system back went straight to the app's and was never guarded. Save and the delete buttons read their
 * write's phase from the state.
 *
 * Runs Compose under Robolectric on a real [NavigationViewModel], three screens deep so that a second pop shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CategoriesScreenGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val back = context.getString(R.string.action_back)
    private val navigation = NavigationViewModel().apply {
        navigateTo(Screen.Settings)
        navigateToCategories()
    }

    @Test
    fun `two quick taps on the back arrow go back one screen`() {
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performTouchInput {
            click()
            click()
        }
        settle()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    fun `the back arrow and the system back inside one window go back one screen`() {
        lateinit var systemBack: OnBackPressedDispatcher
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            // The app's own back, which MainActivity registers before any screen past Home is shown, so the
            // screen's handler is the later one and answers first.
            BackHandler { navigation.goBack() }
            ComiquetaThemeContent { CategoriesScreen(navigationViewModel = navigation, viewModel = newViewModel()) }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(back).performClick()
        composeRule.runOnUiThread { systemBack.onBackPressed() }
        settle()

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    fun `Save is off while a category is being written`() {
        composeRule.setContent {
            ComiquetaThemeContent {
                CategoryEditDialog(uiState = CategoriesUIState(newCategoryName = "Marvel", isSaving = true), onIntent = null)
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.action_save)).assertIsNotEnabled()
    }

    @Test
    fun `every delete button is off while a category is being deleted`() {
        composeRule.setContent {
            ComiquetaThemeContent {
                CategoriesContent(uiState = CategoriesUIState(categories = listOf(MARVEL, DC), isDeleting = true))
            }
        }

        listOf(MARVEL, DC).forEach { category ->
            composeRule.onNodeWithContentDescription(context.getString(R.string.delete_category_desc, category.name)).assertIsNotEnabled()
        }
    }

    @Test
    fun `the buttons of a category say which one they edit or delete`() {
        composeRule.setContent {
            ComiquetaThemeContent { CategoriesContent(uiState = CategoriesUIState(categories = listOf(MARVEL, DC))) }
        }

        listOf("Edit category Marvel", "Delete category Marvel", "Edit category DC", "Delete category DC").forEach {
            composeRule.onNodeWithContentDescription(it).assertIsEnabled()
        }
    }

    private fun show() {
        composeRule.setContent {
            ComiquetaThemeContent { CategoriesScreen(navigationViewModel = navigation, viewModel = newViewModel()) }
        }
        composeRule.waitForIdle()
    }

    /** Back goes through the view model's effect, so the frames that deliver it have to run before the stack is read. */
    private fun settle() {
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    private fun newViewModel(): CategoriesViewModel {
        val getCategories: GetCategoriesUseCase = mock()
        whenever(getCategories.invoke()).thenReturn(flowOf(listOf(MARVEL, DC)))
        return CategoriesViewModel(
            getCategories,
            mock<AddCategoryUseCase>(),
            mock<UpdateCategoryUseCase>(),
            mock<DeleteCategoryUseCase>(),
            context
        )
    }

    private companion object {
        val MARVEL = Category(id = 7L, name = "Marvel", createdAt = 1_000L)
        val DC = Category(id = 8L, name = "DC", createdAt = 2_000L)
    }
}
