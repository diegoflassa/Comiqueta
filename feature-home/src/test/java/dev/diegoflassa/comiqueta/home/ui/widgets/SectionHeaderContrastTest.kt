package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * In the dark theme the two view buttons had each other's colours: the view in use was the pale one and the other stood
 * out, the opposite of the category tabs beside them. Measured from the pixels, the commonest being the page, in both
 * themes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SectionHeaderContrastTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the list button stands out in the dark theme while the list is shown`() =
        assertStandsOut(darkTheme = true, shown = ViewMode.LIST)

    @Test
    fun `the grid button stands out in the dark theme while the grid is shown`() =
        assertStandsOut(darkTheme = true, shown = ViewMode.GRID)

    @Test
    fun `the list button stands out in the light theme while the list is shown`() =
        assertStandsOut(darkTheme = false, shown = ViewMode.LIST)

    @Test
    fun `the grid button stands out in the light theme while the grid is shown`() =
        assertStandsOut(darkTheme = false, shown = ViewMode.GRID)

    private fun assertStandsOut(darkTheme: Boolean, shown: ViewMode) {
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) {
                Surface(color = ComiquetaTheme.colorScheme.background) {
                    SectionHeader(
                        title = "All Comics",
                        isExpanded = true,
                        onHeaderClick = {},
                        viewModes = ViewModeChoice(shown)
                    )
                }
            }
        }

        val list = contrast(R.string.view_as_list_description)
        val grid = contrast(R.string.view_as_grid_description)
        if (shown == ViewMode.LIST) assertThat(list).isGreaterThan(grid) else assertThat(grid).isGreaterThan(list)
    }

    private fun contrast(@StringRes button: Int): Double {
        val map = composeRule.onNodeWithContentDescription(context.getString(button)).captureToImage().toPixelMap()
        val pixels = (0 until map.height).flatMap { y -> (0 until map.width).map { x -> map[x, y] } }
        val page = pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
        return pixels.maxOf { ratio(it, page) }
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }
}
