package dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The page curl composes the previous, current and next page in one place, the previous one on top and turned out of
 * sight. Accessibility is told about the page on screen only: it used to read out the previous page instead.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PageFlipSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val state = PageCurlState(initialCurrent = 1)

    @Test
    fun `only the page on screen is exposed to accessibility`() {
        show(count = 3)

        assertOnlyExposed(page = 1, count = 3)
    }

    @Test
    fun `the exposed page follows a turn`() {
        show(count = 4)

        composeRule.runOnIdle { state.current = 2 }

        assertOnlyExposed(page = 2, count = 4)
    }

    private fun show(count: Int) {
        composeRule.setContent {
            PageFlip(modifier = Modifier.fillMaxSize(), count = count, state = state) { index ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = "page $index" }
                )
            }
        }
    }

    private fun assertOnlyExposed(page: Int, count: Int) {
        composeRule.waitForIdle()
        (0 until count).forEach { index ->
            val node = composeRule.onNodeWithContentDescription("page $index")
            if (index == page) node.assertExists() else node.assertDoesNotExist()
        }
    }
}
