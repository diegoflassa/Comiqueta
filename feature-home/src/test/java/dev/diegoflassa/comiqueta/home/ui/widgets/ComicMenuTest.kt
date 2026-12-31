package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The menu on a comic, in the list and on a cover, the choice of a category, and what an empty tab says. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicMenuTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()
    private val akira = Comic(filePath = "content://lib/akira", title = "Akira")

    @Test
    fun `a comic in the list is marked as a favourite from its menu, without opening it`() {
        show { ComicListItem(comic = akira, onIntent = { intents += it }) }

        openMenu()
        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE)
            .assertTextContains(context.getString(R.string.home_widgets_favorite_add))
            .performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.SetFavorite(akira, true)) }
        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE).assertDoesNotExist()
    }

    @Test
    fun `a favourite on a cover is unmarked from its menu`() {
        val favorite = akira.copy(isFavorite = true)
        show { ComicCoverItem(comic = favorite, onIntent = { intents += it }) }

        openMenu()
        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE)
            .assertTextContains(context.getString(R.string.home_widgets_favorite_remove))
            .performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.SetFavorite(favorite, false)) }
    }

    @Test
    fun `the menu asks for a category`() {
        show { ComicCoverItem(comic = akira, onIntent = { intents += it }) }

        openMenu()
        composeRule.onNodeWithTag(ComicMenuTestTags.CATEGORY).performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.ChooseCategory(akira)) }
    }

    @Test
    fun `a comic that has not arrived has no menu`() {
        show { ComicListItem(comic = null, onIntent = { intents += it }) }

        composeRule.onNodeWithTag(ComicMenuTestTags.BUTTON).assertDoesNotExist()
    }

    @Test
    fun `the dialog marks the comic's category and offers every one but the built-in`() {
        showDialog(all, Category(MANGA, "Manga", 0), Category(CLASSICS, "Classics", 0))

        composeRule.onNodeWithText("Manga").assertIsSelected()
        composeRule.onNodeWithText("Classics").assertIsNotSelected()
        composeRule.onNodeWithText(Category.ALL_NAME).assertDoesNotExist()

        composeRule.onNodeWithText("Classics").performClick()
        composeRule.onNodeWithText(context.getString(R.string.home_widgets_no_category)).performClick()
        composeRule.runOnIdle {
            assertThat(intents)
                .containsExactly(HomeIntent.CategoryChosen(CLASSICS), HomeIntent.CategoryChosen(null)).inOrder()
        }
    }

    @Test
    fun `with no category of the user's the dialog says where to make one`() {
        showDialog(all)

        composeRule.onNodeWithText(context.getString(R.string.home_widgets_no_categories)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.home_widgets_no_category)).assertDoesNotExist()
    }

    @Test
    fun `an empty favourites tab says how to get one, and does not ask for a folder`() {
        show { EmptyStateContent(tab = BottomNavItems.FAVORITES, onIntent = { intents += it }) }

        composeRule.onNodeWithText(context.getString(R.string.home_widgets_empty_favorites)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.add_folder_button)).assertDoesNotExist()
    }

    @Test
    fun `an empty library asks for a folder`() {
        show { EmptyStateContent(tab = BottomNavItems.HOME, onIntent = { intents += it }) }

        composeRule.onNodeWithText(context.getString(R.string.add_folder_button)).performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.AddFolderClicked) }
    }

    @Test
    fun `while a folder is being added, the button adds no other`() {
        show { EmptyStateContent(addFolderInFlight = true, onIntent = { intents += it }) }

        composeRule.onNodeWithText(context.getString(R.string.add_folder_button)).performClick()

        composeRule.runOnIdle { assertThat(intents).isEmpty() }
    }

    private fun showDialog(vararg categories: Category) = show {
        ComicCategoryDialog(akira.copy(categoryId = MANGA), categories.toList(), onIntent = { intents += it })
    }

    private fun openMenu() {
        composeRule.onNodeWithContentDescription(context.getString(R.string.home_widgets_comic_menu_desc, "Akira"))
            .performClick()
    }

    private fun show(content: @Composable () -> Unit) = composeRule.setContent { ComiquetaThemeContent { content() } }

    private companion object {
        const val MANGA = 2L
        const val CLASSICS = 3L
        val all = Category(Category.ALL_ID, Category.ALL_NAME, 0)
    }
}
