package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What a screen reader is told by Home's widgets. Colour alone marks the open destination and the view in use, so a
 * reader who cannot see it needs the selected state; and a name that both the icon and the text carry is read twice.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeWidgetSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the bottom bar says which destination is open`() {
        showBottomBar()

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.CATALOG)
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.HOME).assertIsNotSelected()
    }

    @Test
    fun `a destination's name is read once`() {
        showBottomBar()

        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.CATALOG)
            .assertTextEquals(context.getString(R.string.bottom_nav_catalog))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun `the view buttons say which view is in use`() {
        composeRule.setContent {
            ComiquetaThemeContent {
                SectionHeader(
                    title = "Latest comics",
                    isExpanded = true,
                    showGridListOption = true,
                    onHeaderClick = {},
                    currentViewMode = ViewMode.GRID,
                )
            }
        }

        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_grid_description)).assertIsSelected()
        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_list_description)).assertIsNotSelected()
    }

    @Test
    fun `a comic's title is read once in the list`() {
        composeRule.setContent {
            ComiquetaThemeContent { ComicListItem(comic = Comic(filePath = "content://comics/akira.cbz", title = "Akira")) }
        }

        composeRule.onNodeWithText("Akira").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    private fun showBottomBar() = composeRule.setContent {
        ComiquetaThemeContent { HomeBottomAppBar(uiState = HomeUIState(currentBottomNavItem = BottomNavItems.CATALOG)) }
    }
}
