package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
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
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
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
 * The search box keeps Material's height, which a finger can hit and which shows a line of text whole in any window. It
 * once sat at 40 dp with the field's padding left in, and neither the placeholder nor the typed text could be read.
 * Native graphics, so that a line of text has its real height.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComicSearchFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val intents = mutableListOf<HomeIntent>()

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `a small phone shows the typed text whole, in a 56 dp box between the page margins`() {
        show(query = QUERY)

        assertWholeLineShows(composeRule.onNode(hasSetTextAction()))
        composeRule.onNode(hasSetTextAction()).assertHeightIsEqualTo(56.dp).assertWidthIsEqualTo(328.dp)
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
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `a wide window keeps the box as wide as a form, in the middle`() {
        show(query = "")

        val box = composeRule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()

        assertThat((box.right - box.left).value).isWithin(0.5f).of(640f)
        assertThat(box.left.value).isWithin(0.5f).of(80f)
    }

    @Test
    fun `what is typed reaches the search state the ViewModel watches`() {
        val searchField = show(query = "")

        composeRule.onNode(hasSetTextAction()).performTextInput(QUERY)

        assertThat(searchField.text.toString()).isEqualTo(QUERY)
    }

    @Test
    fun `an empty box offers nothing to clear`() {
        show(query = "")

        composeRule.onNodeWithContentDescription(context.getString(R.string.home_widgets_clear_search)).assertDoesNotExist()
    }

    @Test
    fun `clearing asks the ViewModel to, empties the box and leaves it ready to type in`() {
        val searchField = show(query = "")
        composeRule.onNode(hasSetTextAction()).performClick().performTextInput(QUERY)

        composeRule.onNodeWithContentDescription(context.getString(R.string.home_widgets_clear_search)).performClick()

        composeRule.onNode(hasSetTextAction()).assertIsFocused()
        assertThat(intents).containsExactly(HomeIntent.ClearSearch)
        assertThat(searchField.text.toString()).isEmpty()
    }

    @Test
    fun `the keyboard's Search key puts the keyboard away and keeps what was typed`() {
        val searchField = show(query = QUERY)
        composeRule.onNode(hasSetTextAction()).performClick().assertIsFocused()

        composeRule.onNode(hasSetTextAction()).performImeAction()

        composeRule.onNode(hasSetTextAction()).assertIsNotFocused()
        assertThat(searchField.text.toString()).isEqualTo(QUERY)
    }

    /** Clearing empties the box here as the ViewModel does, which owns its text. */
    private fun show(query: String): TextFieldState {
        val searchField = TextFieldState(query)
        composeRule.setContent {
            val none = remember { MutableStateFlow(PagingData.from(emptyList<Comic>())) }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = HomeUIState(searchField = searchField, searchQuery = query),
                        comics = none,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    onIntent = { intent ->
                        intents += intent
                        if (intent == HomeIntent.ClearSearch) searchField.clearText()
                    }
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
