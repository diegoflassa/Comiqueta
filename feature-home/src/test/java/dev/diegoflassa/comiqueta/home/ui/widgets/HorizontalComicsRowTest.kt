package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A shelf's covers have one width for the window, and the mark under them is there only when the row can scroll. It
 * used to count pages of four comics, so it showed under a row that was all in sight.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class HorizontalComicsRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `no mark stands under a row that is all in sight`() {
        show(comicCount = 2)

        composeRule.onNodeWithTag(HomeScreenTestTags.SHELF_SCROLL_HINT).assertDoesNotExist()
    }

    /** More comics than a page of four once held, and still all in sight. */
    @Test
    @Config(qualifiers = "w840dp-h1000dp-xhdpi")
    fun `no mark stands under five comics a tablet shows at once`() {
        show(comicCount = 5)

        composeRule.onNodeWithTag(HomeScreenTestTags.SHELF_SCROLL_HINT).assertDoesNotExist()
    }

    @Test
    fun `the mark follows the row from its start to its end`() {
        show(comicCount = COMICS)
        val track = composeRule.onNodeWithTag(HomeScreenTestTags.SHELF_SCROLL_HINT).getUnclippedBoundsInRoot()
        assertThat(thumb().left.value).isWithin(1f).of(track.left.value)

        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(COMICS - 1)
        composeRule.waitForIdle()

        assertThat(thumb().right.value).isWithin(1f).of(track.right.value)
    }

    @Test
    fun `a phone's shelf covers are 112 wide`() {
        show(comicCount = 2)

        composeRule.onNodeWithText("Comic 0").assertWidthIsEqualTo(112.dp)
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun `a wider window's shelf covers are 128 wide`() {
        show(comicCount = 2)

        composeRule.onNodeWithText("Comic 0").assertWidthIsEqualTo(128.dp)
    }

    private fun thumb() = composeRule.onNodeWithTag(HomeScreenTestTags.SHELF_SCROLL_THUMB).getUnclippedBoundsInRoot()

    private fun show(comicCount: Int) {
        val comics = List(comicCount) { Comic(filePath = "content://comics/$it.cbz", title = "Comic $it") }
        composeRule.setContent {
            ComiquetaThemeContent {
                HorizontalComicsRow(comics = rememberPreviewLazyPagingItems(comics), windowLayout = rememberWindowLayout())
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val COMICS = 20
    }
}
