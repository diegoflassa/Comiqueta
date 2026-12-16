package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The tick on a comic that has been read is all that says so, and it used to say nothing to a screen reader, on the
 * list row and on the cover alike.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReadBadgeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val badge = ApplicationProvider.getApplicationContext<Context>().getString(R.string.home_widgets_read_badge_desc)

    @Test
    fun `a read comic's list row says it has been read`() {
        composeRule.setContent { ComiquetaThemeContent { ComicListItem(comic = comic(hasBeenRead = true)) } }

        badges().assertCountEquals(1)
    }

    @Test
    fun `an unread comic's list row does not`() {
        composeRule.setContent { ComiquetaThemeContent { ComicListItem(comic = comic(hasBeenRead = false)) } }

        badges().assertCountEquals(0)
    }

    @Test
    fun `a read comic's cover says it has been read`() {
        composeRule.setContent { ComiquetaThemeContent { ComicCoverItem(comic = comic(hasBeenRead = true)) } }

        badges().assertCountEquals(1)
    }

    @Test
    fun `an unread comic's cover does not`() {
        composeRule.setContent { ComiquetaThemeContent { ComicCoverItem(comic = comic(hasBeenRead = false)) } }

        badges().assertCountEquals(0)
    }

    private fun badges() = composeRule.onAllNodesWithContentDescription(badge, useUnmergedTree = true)

    private fun comic(hasBeenRead: Boolean) =
        Comic(filePath = "content://comics/akira.cbz", title = "Akira", pageCount = 22, hasBeenRead = hasBeenRead)
}
