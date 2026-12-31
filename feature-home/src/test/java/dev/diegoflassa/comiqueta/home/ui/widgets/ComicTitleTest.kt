package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A comic's title has two lines, under its cover and in its list row. It had one with no ellipsis in the row, so
 * "Volume 12" read as "Volume", and under a cover it was not written at all.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComicTitleTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a title of two words is not cut under a cover at twice the letter size`() {
        showAtTwiceTheLetterSize { ComicCoverItem(comic = comic(SHORT), modifier = Modifier.width(104.dp)) }

        val layout = layoutOf(SHORT)
        assertThat(layout.lineCount).isEqualTo(2)
        assertThat(layout.didOverflowHeight).isFalse()
        assertThat(layout.isLineEllipsized(1)).isFalse()
        val title = composeRule.onNodeWithText(SHORT, useUnmergedTree = true)
        assertThat(title.getBoundsInRoot()).isEqualTo(title.getUnclippedBoundsInRoot())
    }

    @Test
    fun `a long title takes two lines of a list row and ends in an ellipsis`() {
        composeRule.setContent { ComiquetaThemeContent { ComicListItem(comic = comic(LONG)) } }

        val layout = layoutOf(LONG)
        assertThat(layout.lineCount).isEqualTo(2)
        assertThat(layout.isLineEllipsized(1)).isTrue()
    }

    private fun showAtTwiceTheLetterSize(content: @Composable () -> Unit) {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                ComiquetaThemeContent { content() }
            }
        }
    }

    private fun layoutOf(title: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(title, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> check(read(results)) }
        return results.single()
    }

    private fun comic(title: String) = Comic(filePath = "content://comics/volume.cbz", title = title)

    private companion object {
        const val SHORT = "Volume 12"
        const val LONG = "The Incredibly Long and Winding Title of a Comic Book That Goes On And On And On"
    }
}
