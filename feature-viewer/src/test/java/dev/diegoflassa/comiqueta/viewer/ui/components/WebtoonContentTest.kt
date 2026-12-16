package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performScrollToIndex
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The page the webtoon reader reports is what the reading position is saved from (KI-08): the page the reader scrolled
 * to, against the page the viewer is on now, and nothing when the viewer itself moved the list.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WebtoonContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var currentPage by mutableIntStateOf(0)
    private val reported = mutableListOf<Int>()

    @Test
    fun `scrolling reports the page at the top`() {
        show(openOn = 0)

        scrollTo(3)

        assertThat(reported).containsExactly(3)
    }

    @Test
    fun `opening on a saved page reports nothing until the reader scrolls`() {
        show(openOn = 6)
        assertThat(reported).isEmpty()

        scrollTo(2)

        assertThat(reported).containsExactly(2)
    }

    @Test
    fun `a page the viewer moves to is not reported back`() {
        show(openOn = 0)

        currentPage = 5
        composeRule.waitForIdle()

        assertThat(reported).isEmpty()
    }

    @Test
    fun `scrolling back to the page the reader opened on is reported`() {
        show(openOn = 0)
        currentPage = 5
        composeRule.waitForIdle()

        scrollTo(0)

        assertThat(reported).containsExactly(0)
    }

    private fun show(openOn: Int) {
        currentPage = openOn
        composeRule.setContent {
            ComiquetaThemeContent {
                WebtoonContent(
                    uiState = ViewerUIState(pageCount = PAGE_COUNT, currentPage = currentPage),
                    onPageSelected = {
                        reported += it
                        currentPage = it
                    },
                    onToggleUi = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun scrollTo(page: Int) {
        composeRule.onNode(hasScrollAction()).performScrollToIndex(page)
        composeRule.waitForIdle()
    }

    private companion object {
        const val PAGE_COUNT = 10
    }
}
