package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Held, a comic opens its menu and stays shut: as a row, as a cover and on a shelf. A tap still opens it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class ComicLongPressTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<HomeIntent>()
    private val vibrations = mutableListOf<HapticFeedbackType>()
    private val akira = Comic(filePath = "content://lib/akira", title = "Akira")

    @Test
    fun `held in the list, a comic shows its menu and does not open`() {
        showRow()

        assertHoldingShowsTheMenuOnly()
    }

    @Test
    fun `held on its cover, a comic shows its menu and does not open`() {
        showCover()

        assertHoldingShowsTheMenuOnly()
    }

    @Test
    fun `held on a shelf, a comic shows its menu and does not open`() {
        showShelf()

        assertHoldingShowsTheMenuOnly()
    }

    @Test
    fun `tapped in the list, a comic opens once`() {
        showRow()

        assertTappingOpensOnce()
    }

    @Test
    fun `tapped on its cover, a comic opens once`() {
        showCover()

        assertTappingOpensOnce()
    }

    @Test
    fun `tapped on a shelf, a comic opens once`() {
        showShelf()

        assertTappingOpensOnce()
    }

    @Test
    fun `holding a comic vibrates once`() {
        showCover()

        comic().performTouchInput { longClick() }

        composeRule.runOnIdle { assertThat(vibrations).containsExactly(HapticFeedbackType.LongPress) }
    }

    @Test
    fun `a screen reader is told what holding does`() {
        showRow()

        val label = context.getString(R.string.home_widgets_comic_menu_long_press)
        comic().assert(
            SemanticsMatcher("long press is named '$label'") {
                it.config.getOrNull(SemanticsActions.OnLongClick)?.label == label
            }
        )
    }

    @Test
    fun `while the comics are locked, holding one shows no menu`() {
        show { ComicListItem(comic = akira, enabled = false, onIntent = { intents += it }) }

        comic().performTouchInput { longClick() }

        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE).assertDoesNotExist()
        composeRule.runOnIdle { assertThat(intents).isEmpty() }
    }

    @Test
    fun `a comic that has not arrived has nothing to hold for`() {
        show { ComicCoverItem(comic = null, onIntent = { intents += it }) }

        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick)).assertDoesNotExist()
    }

    private fun assertHoldingShowsTheMenuOnly() {
        comic().performTouchInput { longClick() }

        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE).assertExists()
        composeRule.runOnIdle { assertThat(intents).isEmpty() }
        // The menu that holding opens is the one the button opens, with the same entries at work
        composeRule.onNodeWithTag(ComicMenuTestTags.CATEGORY).performClick()
        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.ChooseCategory(akira)) }
    }

    private fun assertTappingOpensOnce() {
        comic().performClick()

        composeRule.runOnIdle { assertThat(intents).containsExactly(HomeIntent.ComicSelected(akira)) }
        composeRule.onNodeWithTag(ComicMenuTestTags.FAVORITE).assertDoesNotExist()
        assertThat(vibrations).isEmpty()
    }

    private fun comic() = composeRule.onNodeWithText("Akira")

    private fun showRow() = show { ComicListItem(comic = akira, onIntent = { intents += it }) }

    private fun showCover() = show { ComicCoverItem(comic = akira, onIntent = { intents += it }) }

    private fun showShelf() = show {
        HorizontalComicsRow(
            comics = rememberPreviewLazyPagingItems(listOf(akira)),
            windowLayout = rememberWindowLayout(),
            onIntent = { intents += it }
        )
    }

    private fun show(content: @Composable () -> Unit) {
        val haptics = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                vibrations += hapticFeedbackType
            }
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) { ComiquetaThemeContent { content() } }
        }
        composeRule.waitForIdle()
    }
}
