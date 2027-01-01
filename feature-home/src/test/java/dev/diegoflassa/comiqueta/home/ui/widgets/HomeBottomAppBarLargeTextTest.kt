package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.TextUnit
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The bar's four names at a large font size. Each has a fixed share of the bar, and a name that did not fit broke in two,
 * with the second half cut off ("Favorit").
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-port-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeBottomAppBarLargeTextTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `at twice the font size every name is whole`() {
        assertWholeAndOfOneSize(showAt(fontScale = 2f))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port-420dpi")
    fun `at twice the font size every name is whole on the narrowest phone`() {
        assertWholeAndOfOneSize(showAt(fontScale = 2f))
    }

    @Test
    @Config(qualifiers = "de-w360dp-h640dp-port-420dpi")
    fun `at twice the font size the longer German names are whole`() {
        assertWholeAndOfOneSize(showAt(fontScale = 2f))
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-mdpi")
    fun `at twice the font size every name is whole on a tablet`() {
        assertWholeAndOfOneSize(showAt(fontScale = 2f))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port-420dpi")
    fun `at the normal font size the names keep the size of the design`() {
        val names = showAt(fontScale = 1f)

        assertThat(names.map { it.layoutInput.style.fontSize.value }.distinct()).containsExactly(DESIGN_LABEL_SP)
    }

    private fun showAt(fontScale: Float): List<TextLayoutResult> {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.setContent { ComiquetaThemeContent { HomeBottomAppBar() } }
        return HomeDestination.entries.map { destination ->
            val layouts = mutableListOf<TextLayoutResult>()
            composeRule.onNodeWithTag(destination.testTag)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertThat(it(layouts)).isTrue() }
            layouts.single()
        }
    }

    private fun assertWholeAndOfOneSize(names: List<TextLayoutResult>) {
        names.forEach { name ->
            assertThat(name.lineCount).isEqualTo(1)
            // The whole name is on that line, and the line was not cut in height
            assertThat(name.getLineEnd(0)).isEqualTo(name.layoutInput.text.length)
            assertThat(name.didOverflowHeight).isFalse()
        }
        val sizes: List<TextUnit> = names.map { it.layoutInput.style.fontSize }
        assertThat(sizes.distinct()).hasSize(1)
    }

    private companion object {
        /** The label's size in the 360 wide design, which is the window's width here. */
        const val DESIGN_LABEL_SP = 10f
    }
}
