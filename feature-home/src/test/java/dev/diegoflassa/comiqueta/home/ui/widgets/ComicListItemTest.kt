package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Home list row shows where the reader is in each comic (KI-08) - the page number, out of the counted pages -
 * where it used to show "Chapter 0 - Page 0" for every comic, from two model fields nothing ever filled in.
 *
 * The row is one clickable card, which merges its children's semantics, so the finders read the unmerged tree.
 *
 * Runs Compose under Robolectric. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime
 * for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicListItemTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a comic in progress shows its page out of the total, with a progress bar`() {
        show(Comic(filePath = PATH, title = "Akira", lastPageRead = 10, pageCount = 22))

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("Page 11 of 22")
        composeRule.onAllNodesWithTag(ComicListItemTestTags.PROGRESS, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun `a finished comic shows its last page and no progress bar`() {
        show(Comic(filePath = PATH, title = "Akira", lastPageRead = 21, pageCount = 22, hasBeenRead = true))

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("Page 22 of 22")
        composeRule.onAllNodesWithTag(ComicListItemTestTags.PROGRESS, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun `a comic not opened yet shows its first page and no progress bar`() {
        show(Comic(filePath = PATH, title = "Akira", lastPageRead = 0, pageCount = 22))

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("Page 1 of 22")
        composeRule.onAllNodesWithTag(ComicListItemTestTags.PROGRESS, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun `a comic whose pages are not counted shows its page alone`() {
        show(Comic(filePath = PATH, title = "Akira", lastPageRead = 10, pageCount = 0))

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("Page 11")
        composeRule.onAllNodesWithTag(ComicListItemTestTags.PROGRESS, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun `a placeholder row keeps an empty line where the page goes`() {
        show(null)

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("")
    }

    @Test
    @Config(qualifiers = "pt-rBR")
    fun `the page is worded in the reader's language`() {
        show(Comic(filePath = PATH, title = "Akira", lastPageRead = 10, pageCount = 22))

        composeRule.onNodeWithTag(ComicListItemTestTags.READING_POSITION, useUnmergedTree = true).assertTextEquals("Página 11 de 22")
    }

    private fun show(comic: Comic?) {
        composeRule.setContent {
            ComiquetaThemeContent { ComicListItem(comic = comic) }
        }
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
    }
}
