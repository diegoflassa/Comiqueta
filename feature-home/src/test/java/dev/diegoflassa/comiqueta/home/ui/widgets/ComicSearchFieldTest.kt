package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The search box is lower than Material's text field and shrinks with the window. An `OutlinedTextField` of that
 * height kept 16 dp of padding above and below its text, so on a small phone or in split screen neither the
 * placeholder nor what was typed could be read. Native graphics, so that a line of text has its real height.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComicSearchFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `a small phone shows the typed text whole, in a box of the design's height`() {
        show(query = QUERY)

        assertWholeLineShows(composeRule.onNode(hasSetTextAction()))
        composeRule.onNode(hasSetTextAction()).assertHeightIsEqualTo(40.dp)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `a small phone shows the placeholder whole`() {
        show(query = "")

        val placeholder = context.getString(R.string.search_comics_placeholder)
        assertWholeLineShows(composeRule.onNodeWithText(placeholder, useUnmergedTree = true))
    }

    @Test
    @Config(qualifiers = "w411dp-h486dp-420dpi")
    fun `half a split screen shows the typed text whole`() {
        show(query = QUERY)

        assertWholeLineShows(composeRule.onNode(hasSetTextAction()))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `a large font grows the box instead of losing the text`() {
        RuntimeEnvironment.setFontScale(2f)

        show(query = QUERY)

        assertWholeLineShows(composeRule.onNode(hasSetTextAction()))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `the search icon and the text keep their places in the box`() {
        show(query = "")

        val description = context.getString(R.string.search_icon_description)
        val icon = composeRule.onNodeWithContentDescription(description, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val box = composeRule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        val placeholder = context.getString(R.string.search_comics_placeholder)
        val text = composeRule.onNodeWithText(placeholder, useUnmergedTree = true).getUnclippedBoundsInRoot()

        // Material's layout: an 18 dp icon centred in 48 dp of room, then the text 4 dp after that room.
        assertThat((icon.left - box.left).value).isWithin(0.5f).of(15f)
        assertThat((text.left - box.left).value).isWithin(0.5f).of(52f)
    }

    @Test
    fun `what is typed reaches the search state the ViewModel watches`() {
        val searchField = show(query = "")

        composeRule.onNode(hasSetTextAction()).performTextInput(QUERY)

        assertThat(searchField.text.toString()).isEqualTo(QUERY)
    }

    private fun show(query: String): TextFieldState {
        val searchField = TextFieldState(query)
        composeRule.setContent {
            val none = remember { MutableStateFlow(PagingData.from(emptyList<Comic>())) }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = HomeUIState(isLoading = false, searchField = searchField, searchQuery = query),
                        comics = none,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    onIntent = {}
                )
            }
        }
        return searchField
    }

    private fun assertWholeLineShows(node: SemanticsNodeInteraction) {
        val layouts = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getLayout ->
            assertThat(getLayout(layouts)).isTrue()
        }

        assertThat(layouts.single().didOverflowHeight).isFalse()
    }

    private companion object {
        const val QUERY = "Hellboy"
    }
}
