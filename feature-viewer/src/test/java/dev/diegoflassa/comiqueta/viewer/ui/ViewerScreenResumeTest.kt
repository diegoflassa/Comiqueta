package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The paged viewer opens on the page the comic resumes at and stays there (KI-08). Its page-curl state is created
 * once per comic and page layout, seeded with the page - or, two pages to a spread, the spread - the reader is on;
 * any other seed makes the screen ask the view model for a different page the moment it opens, which is the jump
 * this pins: in double-page mode the state was seeded with a page index where a spread index belongs.
 *
 * Runs Compose under Robolectric. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime
 * for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerScreenResumeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<ViewerIntent>()

    private val pagesAskedFor: List<Int>
        get() = intents.filterIsInstance<ViewerIntent.GoToPage>().map { it.pageNumber }

    @Test
    fun `one page at a time, the viewer opens on the saved page and asks for no other`() {
        show(opened(currentPage = 7, doublePage = false))

        assertThat(pagesAskedFor).isEmpty()
    }

    @Test
    fun `two pages to a spread, the viewer opens on the spread holding the saved page`() {
        show(opened(currentPage = 6, doublePage = true))

        assertThat(pagesAskedFor).isEmpty()
    }

    @Test
    fun `two pages to a spread, a saved right-hand page stays the page the reader is on`() {
        show(opened(currentPage = 7, doublePage = true))

        // Spread 3 holds pages 6 and 7: it is on screen already, so no other page is asked for.
        assertThat(pagesAskedFor).isEmpty()
    }

    @Test
    fun `two pages to a spread, a chosen right-hand page is not replaced by the page beside it`() {
        var state by mutableStateOf(opened(currentPage = 0, doublePage = true))
        composeRule.setContent {
            ComiquetaThemeContent { ViewerScreenContent(uiState = state, onBack = {}, onIntent = { intents += it }) }
        }
        composeRule.waitForIdle()

        state = state.copy(currentPage = 5)
        composeRule.waitForIdle()

        assertThat(pagesAskedFor).isEmpty()
    }

    @Test
    fun `a page the view model moved to is followed without being sent back`() {
        var state by mutableStateOf(opened(currentPage = 7, doublePage = false))
        composeRule.setContent {
            ComiquetaThemeContent { ViewerScreenContent(uiState = state, onBack = {}, onIntent = { intents += it }) }
        }
        composeRule.waitForIdle()

        state = state.copy(currentPage = 12)
        composeRule.waitForIdle()

        assertThat(pagesAskedFor).isEmpty()
    }

    @Test
    fun `another comic opens on its own saved page, not on the page the last one was at`() {
        var state by mutableStateOf(opened(currentPage = 7, doublePage = false))
        composeRule.setContent {
            ComiquetaThemeContent { ViewerScreenContent(uiState = state, onBack = {}, onIntent = { intents += it }) }
        }
        composeRule.waitForIdle()

        state = opened(currentPage = 2, doublePage = false, path = "content://comics/other.cbz")
        composeRule.waitForIdle()

        assertThat(pagesAskedFor).isEmpty()
    }

    private fun show(state: ViewerUIState) {
        composeRule.setContent {
            ComiquetaThemeContent { ViewerScreenContent(uiState = state, onBack = {}, onIntent = { intents += it }) }
        }
        composeRule.waitForIdle()
    }

    private fun opened(currentPage: Int, doublePage: Boolean, path: String = PATH) = ViewerUIState(
        comicTitle = "Akira",
        comicPath = Uri.parse(path),
        currentPage = currentPage,
        pageCount = PAGES,
        readingMode = if (doublePage) ReadingMode.DOUBLE else ReadingMode.SINGLE
    )

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
    }
}
